package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    // тільки активні акції для каруселі
    List<Promotion> findByActiveTrue();
}