package com.mlv.cars.repository;

import com.mlv.cars.model.Rental;
import com.mlv.cars.model.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUserId(Long userId);
    List<Rental> findByCarId(Long carId);
    List<Rental> findByUserIdAndStatus(Long userId, RentalStatus status);
    List<Rental> findByIsPurchaseTrue();
    List<Rental> findByIsPurchaseFalse();
}
