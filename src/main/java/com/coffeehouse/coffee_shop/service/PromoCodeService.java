package com.coffeehouse.coffee_shop.service;

import com.coffeehouse.coffee_shop.model.PromoCode;
import com.coffeehouse.coffee_shop.model.User;
import com.coffeehouse.coffee_shop.repository.PromoCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PromoCodeService {

    private final PromoCodeRepository promoCodeRepository;

    public PromoCode validate(String code) {
        PromoCode promo = promoCodeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Промокод не знайдено"));
        if (promo.isUsed())
            throw new RuntimeException("Промокод вже використано");
        if (promo.getExpiresAt() != null && promo.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Промокод прострочено");
        return promo;
    }

    public void markAsUsed(String code) {
        promoCodeRepository.findByCode(code).ifPresent(promo -> {
            promo.setUsed(true);
            promoCodeRepository.save(promo);
        });
    }

    // Генерація адміном вручну
    public PromoCode generateAdminPromo(int discountPercent, int daysValid) {
        String code = "COFFEE-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return promoCodeRepository.save(PromoCode.builder()
                .code(code).discountPercent(discountPercent)
                .owner(null).used(false)
                .expiresAt(LocalDateTime.now().plusDays(daysValid))
                .build());
    }

    // Генерація промокоду для акції з конкретним кодом
    public PromoCode generateForPromotion(String code, int discountPercent, int daysValid) {
        if (promoCodeRepository.existsByCode(code)) {
            return promoCodeRepository.findByCode(code).get();
        }
        return promoCodeRepository.save(PromoCode.builder()
                .code(code).discountPercent(discountPercent)
                .owner(null).used(false)
                .expiresAt(LocalDateTime.now().plusDays(daysValid))
                .build());
    }

    public PromoCode generateForUser(User user, int discountPercent) {
        String code = "USER-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return promoCodeRepository.save(PromoCode.builder()
                .code(code).discountPercent(discountPercent)
                .owner(user).used(false)
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build());
    }

    public List<PromoCode> getUserPromoCodes(User user) {
        return promoCodeRepository.findByOwner(user);
    }

    public List<PromoCode> getAll() {
        return promoCodeRepository.findAll();
    }
}
