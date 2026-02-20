package com.mlv.cars.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "EUR";

    @Column(unique = true, nullable = false)
    @Builder.Default
    private String iban = UUID.randomUUID().toString();

    @NotBlank
    @Column(name = "owner_first_name", nullable = false)
    private String ownerFirstName;

    @NotBlank
    @Column(name = "owner_last_name", nullable = false)
    private String ownerLastName;

    @NotNull
    @DecimalMin("0.0")
    @Column(nullable = false)
    @Builder.Default
    private BigDecimal amount = BigDecimal.ZERO;

    @OneToOne(mappedBy = "bankAccount")
    private User user;
}
