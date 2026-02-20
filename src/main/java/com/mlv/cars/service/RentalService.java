package com.mlv.cars.service;

import com.mlv.cars.model.*;
import com.mlv.cars.repository.CarRepository;
import com.mlv.cars.repository.RentalRepository;
import com.mlv.cars.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Singleton-scoped service: handles rental and purchase logic.
 * Stateless and thread-safe — shared across all requests.
 */
@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;

    public List<Rental> findAll() {
        return rentalRepository.findAll();
    }

    public Optional<Rental> findById(Long id) {
        return rentalRepository.findById(id);
    }

    public List<Rental> findByUserId(Long userId) {
        return rentalRepository.findByUserId(userId);
    }

    public List<Rental> findAllRentals() {
        return rentalRepository.findByIsPurchaseFalse();
    }

    public List<Rental> findAllPurchases() {
        return rentalRepository.findByIsPurchaseTrue();
    }

    /**
     * Compute rental price based on daily rate and duration.
     */
    public BigDecimal computeRentalPrice(Car car, LocalDateTime start, LocalDateTime end) {
        long days = Duration.between(start, end).toDays();
        if (days < 1) days = 1; // minimum 1 day
        return car.getRentalPricePerDay().multiply(BigDecimal.valueOf(days));
    }

    /**
     * Rent a car: deduct from bank account, create rental record.
     */
    @Transactional
    public Rental rentCar(Long carId, Long userId, LocalDateTime start,
                          LocalDateTime end, String comment) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Voiture introuvable"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        if (!car.getAvailableForRent()) {
            throw new IllegalStateException("Cette voiture n'est pas disponible à la location");
        }

        BigDecimal price = computeRentalPrice(car, start, end);
        BankAccount account = user.getBankAccount();

        if (account == null || account.getAmount().compareTo(price) < 0) {
            throw new IllegalStateException("Solde bancaire insuffisant (nécessaire : €" + price + ")");
        }

        account.setAmount(account.getAmount().subtract(price));

        Rental rental = Rental.builder()
                .car(car)
                .user(user)
                .rentalStart(start)
                .rentalEnd(end)
                .userComment(comment)
                .rentalPrice(price)
                .status(RentalStatus.CONFIRMED)
                .isPurchase(false)
                .build();

        return rentalRepository.save(rental);
    }

    /**
     * Buy a car: deduct car price from bank account, mark car as unavailable.
     */
    @Transactional
    public Rental buyCar(Long carId, Long userId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Voiture introuvable"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        if (!car.getAvailableForSale()) {
            throw new IllegalStateException("Cette voiture n'est pas à vendre");
        }

        BankAccount account = user.getBankAccount();
        BigDecimal price = car.getCarPrice();

        if (account == null || account.getAmount().compareTo(price) < 0) {
            throw new IllegalStateException("Solde bancaire insuffisant (nécessaire : €" + price + ")");
        }

        account.setAmount(account.getAmount().subtract(price));
        car.setAvailableForSale(false);
        car.setAvailableForRent(false);
        carRepository.save(car);

        Rental purchase = Rental.builder()
                .car(car)
                .user(user)
                .rentalStart(LocalDateTime.now())
                .rentalEnd(LocalDateTime.now())
                .rentalPrice(price)
                .status(RentalStatus.COMPLETED)
                .isPurchase(true)
                .build();

        return rentalRepository.save(purchase);
    }

    @Transactional
    public void cancelRental(Long rentalId, Long userId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Location introuvable"));

        if (!rental.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Non autorisé");
        }
        rental.setStatus(RentalStatus.CANCELLED);
        rentalRepository.save(rental);
    }
}
