package com.mlv.cars.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rentals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "rental_start", nullable = false)
    private LocalDateTime rentalStart;

    @Column(name = "rental_end", nullable = false)
    private LocalDateTime rentalEnd;

    @Column(name = "user_comment")
    private String userComment;

    @Column(name = "rental_price")
    private BigDecimal rentalPrice;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RentalStatus status = RentalStatus.PENDING;

    @Column(name = "is_purchase")
    @Builder.Default
    private Boolean isPurchase = false;
}
