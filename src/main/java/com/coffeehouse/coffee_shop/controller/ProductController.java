package com.coffeehouse.coffee_shop.controller;


import com.coffeehouse.coffee_shop.model.*;
import com.coffeehouse.coffee_shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CommentService commentService;
    private final UserService userService;

    // Сторінка товару з описом та коментарями
    @GetMapping("/product/{id}")
    public String productPage(@PathVariable Long id, Model model,
                              @AuthenticationPrincipal UserDetails userDetails) {
        Product product = productService.findById(id);
        model.addAttribute("product", product);
        model.addAttribute("comments", commentService.getByProduct(product));
        model.addAttribute("isAuthenticated", userDetails != null);
        return "product";
    }

    // Додати коментар
    @PostMapping("/product/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @RequestParam String text,
                             @AuthenticationPrincipal UserDetails userDetails) {
        Product product = productService.findById(id);
        User user = userService.findByEmail(userDetails.getUsername());
        commentService.addComment(product, user, text);
        return "redirect:/product/" + id;
    }
}