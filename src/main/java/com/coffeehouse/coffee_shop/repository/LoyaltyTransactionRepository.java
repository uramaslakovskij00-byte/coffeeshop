package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.LoyaltyTransaction;
import com.coffeehouse.coffee_shop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, Long> {

    //історія балів конкретного юзера
    List<LoyaltyTransaction> findByUserOrderByCreatedAtDesc(User user);
}