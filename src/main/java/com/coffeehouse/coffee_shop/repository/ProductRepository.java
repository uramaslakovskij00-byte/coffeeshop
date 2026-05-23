package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(String category);

    List<Product> findByAvailableTrue();

    List<Product> findByCategoryAndAvailableTrue(String category);
}
