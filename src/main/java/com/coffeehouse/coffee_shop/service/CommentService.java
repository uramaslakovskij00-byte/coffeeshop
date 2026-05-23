package com.coffeehouse.coffee_shop.service;

import com.coffeehouse.coffee_shop.model.*;
import com.coffeehouse.coffee_shop.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    public void addComment(Product product, User user, String text) {
        Comment comment = Comment.builder()
                .product(product)
                .user(user)
                .text(text)
                .build();
        commentRepository.save(comment);
    }

    public List<Comment> getByProduct(Product product) {
        return commentRepository.findByProductOrderByCreatedAtDesc(product);
    }

    public List<Comment> getAll() {
        return commentRepository.findAll();
    }

    public List<Comment> getRecent(int limit) {
        return commentRepository.findTopNByOrderByCreatedAtDesc(PageRequest.of(0, limit));
    }

    public void delete(Long id) {
        commentRepository.deleteById(id);
    }
}
