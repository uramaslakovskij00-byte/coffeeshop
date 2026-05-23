package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.Order;
import com.coffeehouse.coffee_shop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // всі замовлення конкретного юзера
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    // замовлення за сьогодні
    @Query("SELECT o FROM Order o WHERE o.createdAt >= :start AND o.createdAt <= :end")
    List<Order> findOrdersBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // загальна виручка за день
    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.createdAt >= :start AND o.createdAt <= :end")
    Double sumRevenuesBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // кількість замовлень за день
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :start AND o.createdAt <= :end")
    Long countOrdersBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}