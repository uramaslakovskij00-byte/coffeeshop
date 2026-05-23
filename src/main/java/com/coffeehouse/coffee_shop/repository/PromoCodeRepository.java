package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.PromoCode;
import com.coffeehouse.coffee_shop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromoCodeRepository extends JpaRepository<PromoCode, Long> {

    Optional<PromoCode> findByCode(String code);


    List<PromoCode> findByOwner(User owner);


    List<PromoCode> findByOwnerAndUsedFalse(User owner);

    boolean existsByCode(String code);
}