package com.mlv.cars.config;

import com.mlv.cars.model.*;
import com.mlv.cars.repository.CarRepository;
import com.mlv.cars.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CarRepository carRepository;

    @Override
    public void run(String... args) {

        // --- Admin user ---
        if (!userRepository.existsByUsername("admin")) {
            BankAccount adminAccount = BankAccount.builder()
                    .ownerFirstName("John")
                    .ownerLastName("Admin")
                    .amount(BigDecimal.valueOf(50000))
                    .currency("EUR")
                    .build();

            userRepository.save(User.builder()
                    .username("admin")
                    .password("admin123")
                    .email("admin@mlv.com")
                    .role(UserRole.ADMIN)
                    .bankAccount(adminAccount)
                    .build());
            log.info("Admin user created: admin / admin123");
        }

        // --- Demo user ---
        if (!userRepository.existsByUsername("nour")) {
            BankAccount userAccount = BankAccount.builder()
                    .ownerFirstName("nour")
                    .ownerLastName("Mahamat")
                    .amount(BigDecimal.valueOf(1300))
                    .currency("EUR")
                    .build();

            userRepository.save(User.builder()
                    .username("nour")
                    .password("nour123")
                    .email("koureguedahir@gmail.com")
                    .role(UserRole.USER)
                    .bankAccount(userAccount)
                    .build());
            log.info("Demo user created: nour / nour123");
        }

        // --- Demo user 2 ---
        if (!userRepository.existsByUsername("john")) {
            BankAccount johnAccount = BankAccount.builder()
                    .ownerFirstName("John")
                    .ownerLastName("Doe")
                    .amount(BigDecimal.valueOf(1500))
                    .currency("EUR")
                    .build();

            userRepository.save(User.builder()
                    .username("john")
                    .password("john123")
                    .email("john@gmail.com")
                    .role(UserRole.USER)
                    .bankAccount(johnAccount)
                    .build());
            log.info("Demo user created: john / john123");
        }

        // --- Sample cars ---
        if (carRepository.count() == 0) {
            carRepository.save(Car.builder()
                    .type(CarType.TESLA)
                    .brand("Audi")
                    .model("A4")
                    .rentalPricePerDay(BigDecimal.valueOf(50))
                    .carPrice(BigDecimal.valueOf(10000))
                    .purchaseDate(LocalDate.of(2014, 11, 1))
                    .maxPassengers(4)
                    .maxSpeed(220)
                    .airConditioner(true)
                    .automaticTransmission(true)
                    .build());

            carRepository.save(Car.builder()
                    .type(CarType.BMW)
                    .brand("BMW")
                    .model("X5")
                    .rentalPricePerDay(BigDecimal.valueOf(80))
                    .carPrice(BigDecimal.valueOf(25000))
                    .purchaseDate(LocalDate.of(2018, 6, 15))
                    .maxPassengers(5)
                    .maxSpeed(240)
                    .airConditioner(true)
                    .automaticTransmission(true)
                    .build());

            carRepository.save(Car.builder()
                    .type(CarType.AUDIT)
                    .brand("Mercedes")
                    .model("Sprinter")
                    .rentalPricePerDay(BigDecimal.valueOf(120))
                    .carPrice(BigDecimal.valueOf(35000))
                    .purchaseDate(LocalDate.of(2020, 3, 22))
                    .maxPassengers(9)
                    .maxSpeed(180)
                    .airConditioner(true)
                    .automaticTransmission(false)
                    .build());

            carRepository.save(Car.builder()
                    .type(CarType.TESLA)
                    .brand("Volkswagen")
                    .model("Golf")
                    .rentalPricePerDay(BigDecimal.valueOf(35))
                    .carPrice(BigDecimal.valueOf(8000))
                    .purchaseDate(LocalDate.of(2016, 9, 10))
                    .maxPassengers(5)
                    .maxSpeed(200)
                    .airConditioner(false)
                    .automaticTransmission(false)
                    .build());

            log.info("Sample cars created.");
        }
    }
}
