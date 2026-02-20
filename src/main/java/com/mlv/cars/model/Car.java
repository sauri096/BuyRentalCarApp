package com.mlv.cars.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cars")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarType type;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "rental_price_per_day", nullable = false)
    private BigDecimal rentalPricePerDay;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "car_price", nullable = false)
    private BigDecimal carPrice;

    @NotBlank
    @Column(nullable = false)
    private String brand;

    @NotBlank
    @Column(nullable = false)
    private String model;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Min(1)
    @Max(20)
    @Column(name = "max_passengers")
    private Integer maxPassengers;

    @Min(0)
    @Column(name = "max_speed")
    private Integer maxSpeed;

    @Column(name = "air_conditioner")
    @Builder.Default
    private Boolean airConditioner = false;

    @Column(name = "automatic_transmission")
    @Builder.Default
    private Boolean automaticTransmission = false;

    @Column(name = "available_for_rent")
    @Builder.Default
    private Boolean availableForRent = true;

    @Column(name = "available_for_sale")
    @Builder.Default
    private Boolean availableForSale = true;

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Rental> rentals = new ArrayList<>();

    public String getDisplayName() {
        return brand + " " + model;
    }
}
