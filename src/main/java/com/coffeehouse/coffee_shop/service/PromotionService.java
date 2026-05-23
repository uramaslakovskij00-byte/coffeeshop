package com.coffeehouse.coffee_shop.service;

import com.coffeehouse.coffee_shop.model.Promotion;
import com.coffeehouse.coffee_shop.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRepository promotionRepository;

    public List<Promotion> getActive() { return promotionRepository.findByActiveTrue(); }
    public List<Promotion> getAll() { return promotionRepository.findAll(); }

    public Promotion save(Promotion promotion) {
        return promotionRepository.save(promotion);
    }

    public void delete(Long id) { promotionRepository.deleteById(id); }

    public Promotion findById(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Акцію не знайдено"));
    }

    public Promotion update(Long id, Promotion updated) {
        Promotion promo = findById(id);
        promo.setTitle(updated.getTitle());
        promo.setDescription(updated.getDescription());
        promo.setImageUrl(updated.getImageUrl());
        promo.setActive(updated.isActive());
        promo.setPromoCode(updated.getPromoCode());
        return promotionRepository.save(promo);
    }
}
