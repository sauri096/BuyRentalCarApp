package com.mlv.cars.service;

import com.mlv.cars.dto.CarDto;
import com.mlv.cars.model.Car;
import com.mlv.cars.model.CarType;
import com.mlv.cars.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Singleton-scoped service: stateless, shared, thread-safe.
 * Manages all Car CRUD operations.
 */
@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;

    public List<Car> findAll() {
        return carRepository.findAll();
    }

    public Optional<Car> findById(Long id) {
        return carRepository.findById(id);
    }

    public List<Car> findAvailableForRent() {
        return carRepository.findByAvailableForRentTrue();
    }

    public List<Car> findAvailableForSale() {
        return carRepository.findByAvailableForSaleTrue();
    }

    public List<Car> findByType(CarType type) {
        return carRepository.findByType(type);
    }

    @Transactional
    public Car createFromDto(CarDto dto) {
        Car car = Car.builder()
                .type(dto.getType())
                .rentalPricePerDay(dto.getRentalPricePerDay())
                .carPrice(dto.getCarPrice())
                .brand(dto.getBrand())
                .model(dto.getModel())
                .purchaseDate(dto.getPurchaseDate())
                .maxPassengers(dto.getMaxPassengers())
                .maxSpeed(dto.getMaxSpeed())
                .airConditioner(dto.getAirConditioner() != null && dto.getAirConditioner())
                .automaticTransmission(dto.getAutomaticTransmission() != null && dto.getAutomaticTransmission())
                .availableForRent(dto.getAvailableForRent() != null ? dto.getAvailableForRent() : true)
                .availableForSale(dto.getAvailableForSale() != null ? dto.getAvailableForSale() : true)
                .build();
        return carRepository.save(car);
    }

    @Transactional
    public Car updateFromDto(Long id, CarDto dto) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Voiture introuvable : " + id));

        car.setType(dto.getType());
        car.setRentalPricePerDay(dto.getRentalPricePerDay());
        car.setCarPrice(dto.getCarPrice());
        car.setBrand(dto.getBrand());
        car.setModel(dto.getModel());
        car.setPurchaseDate(dto.getPurchaseDate());
        car.setMaxPassengers(dto.getMaxPassengers());
        car.setMaxSpeed(dto.getMaxSpeed());
        car.setAirConditioner(dto.getAirConditioner() != null && dto.getAirConditioner());
        car.setAutomaticTransmission(dto.getAutomaticTransmission() != null && dto.getAutomaticTransmission());
        car.setAvailableForRent(dto.getAvailableForRent() != null ? dto.getAvailableForRent() : true);
        car.setAvailableForSale(dto.getAvailableForSale() != null ? dto.getAvailableForSale() : true);

        return carRepository.save(car);
    }

    @Transactional
    public void deleteById(Long id) {
        carRepository.deleteById(id);
    }

    public CarDto toDto(Car car) {
        CarDto dto = new CarDto();
        dto.setType(car.getType());
        dto.setRentalPricePerDay(car.getRentalPricePerDay());
        dto.setCarPrice(car.getCarPrice());
        dto.setBrand(car.getBrand());
        dto.setModel(car.getModel());
        dto.setPurchaseDate(car.getPurchaseDate());
        dto.setMaxPassengers(car.getMaxPassengers());
        dto.setMaxSpeed(car.getMaxSpeed());
        dto.setAirConditioner(car.getAirConditioner());
        dto.setAutomaticTransmission(car.getAutomaticTransmission());
        dto.setAvailableForRent(car.getAvailableForRent());
        dto.setAvailableForSale(car.getAvailableForSale());
        return dto;
    }
}
