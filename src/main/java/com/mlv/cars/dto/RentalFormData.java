package com.mlv.cars.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request-scoped bean: holds temporary rental form data
 * valid only for a single HTTP request/response cycle.
 * Used to pass data between controller processing steps.
 */
@Component
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
@Getter
@Setter
public class RentalFormData {

    private Long carId;
    private LocalDateTime rentalStart;
    private LocalDateTime rentalEnd;
    private String userComment;
    private BigDecimal computedPrice;
    private String errorMessage;
    private boolean valid = true;

    public void validate() {
        if (carId == null) {
            errorMessage = "Veuillez sélectionner une voiture.";
            valid = false;
            return;
        }
        if (rentalStart == null || rentalEnd == null) {
            errorMessage = "Les dates de location sont obligatoires.";
            valid = false;
            return;
        }
        if (!rentalEnd.isAfter(rentalStart)) {
            errorMessage = "La date de fin doit être après la date de début.";
            valid = false;
        }
    }
}
