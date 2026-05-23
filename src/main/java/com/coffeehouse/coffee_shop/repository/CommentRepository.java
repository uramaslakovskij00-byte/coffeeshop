package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.Comment;
import com.coffeehouse.coffee_shop.model.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByProductOrderByCreatedAtDesc(Product product);
    List<Comment> findTopNByOrderByCreatedAtDesc(Pageable pageable);
}
