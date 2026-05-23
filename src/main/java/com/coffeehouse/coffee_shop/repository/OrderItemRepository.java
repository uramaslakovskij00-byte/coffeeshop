package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    //топ товарів по кількості замовлень
    @Query("SELECT oi.product.name, SUM(oi.quantity) as total " +
            "FROM OrderItem oi GROUP BY oi.product.name " +
            "ORDER BY total DESC")
    List<Object[]> findTopProducts();
}