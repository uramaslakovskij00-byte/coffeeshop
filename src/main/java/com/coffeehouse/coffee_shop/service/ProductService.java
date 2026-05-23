package com.coffeehouse.coffee_shop.service;

import com.coffeehouse.coffee_shop.model.Product;
import com.coffeehouse.coffee_shop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Map<String, List<Product>> getMenuGrouped() {
        return productRepository.findByAvailableTrue()
                .stream()
                .collect(Collectors.groupingBy(Product::getCategory));
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не знайдено"));
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    public Product update(Long id, Product updated) {
        Product product = findById(id);
        product.setName(updated.getName());
        product.setDescription(updated.getDescription());
        product.setPrice(updated.getPrice());
        product.setCategory(updated.getCategory());
        product.setImageUrl(updated.getImageUrl());
        product.setAvailable(updated.isAvailable());
        return productRepository.save(product);
    }
}