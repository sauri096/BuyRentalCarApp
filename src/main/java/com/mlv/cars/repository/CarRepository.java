package com.mlv.cars.repository;

import com.mlv.cars.model.Car;
import com.mlv.cars.model.CarType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByAvailableForRentTrue();
    List<Car> findByAvailableForSaleTrue();
    List<Car> findByType(CarType type);
    List<Car> findByBrandContainingIgnoreCase(String brand);
}
