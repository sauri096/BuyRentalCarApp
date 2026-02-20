package com.mlv.cars.dto;

import com.mlv.cars.model.CarType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Prototype-scoped bean: a fresh, independent instance is created
 * every time this DTO is needed — no sharing between users or requests.
 * Used as a form-backing object for car creation/editing.
 */
@Component
@Scope("prototype")
@Getter
@Setter
@NoArgsConstructor
public class CarDto {

    @NotNull(message = "Le type est obligatoire")
    private CarType type;

    @NotNull(message = "Le prix de location est obligatoire")
    @DecimalMin(value = "0.01", message = "Le prix doit être positif")
    private BigDecimal rentalPricePerDay;

    @NotNull(message = "Le prix d'achat est obligatoire")
    @DecimalMin(value = "0.01", message = "Le prix doit être positif")
    private BigDecimal carPrice;

    @NotBlank(message = "La marque est obligatoire")
    private String brand;

    @NotBlank(message = "Le modèle est obligatoire")
    private String model;

    private LocalDate purchaseDate;

    @Min(value = 1, message = "Au moins 1 passager")
    @Max(value = 20, message = "Maximum 20 passagers")
    private Integer maxPassengers;

    @Min(value = 0, message = "La vitesse ne peut pas être négative")
    private Integer maxSpeed;

    private Boolean airConditioner = false;
    private Boolean automaticTransmission = false;
    private Boolean availableForRent = true;
    private Boolean availableForSale = true;
}
