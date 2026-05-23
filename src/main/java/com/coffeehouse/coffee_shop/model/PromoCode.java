package com.coffeehouse.coffee_shop.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "promo_codes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    private int discountPercent;

    @ManyToOne
    @JoinColumn(name = "owner_user_id")
    private User owner;

    private boolean used = false;

    private LocalDateTime expiresAt;
}