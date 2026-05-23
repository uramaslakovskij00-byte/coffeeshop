package com.coffeehouse.coffee_shop.controller;

import com.coffeehouse.coffee_shop.service.ProductService;
import com.coffeehouse.coffee_shop.service.PromotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final PromotionService promotionService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("promotions", promotionService.getActive());
        model.addAttribute("menu", productService.getMenuGrouped());
        return "index";
    }

    // Сторінка всіх акцій
    @GetMapping("/promotions")
    public String promotionsPage(Model model) {
        model.addAttribute("promotions", promotionService.getActive());
        return "promotions";
    }
}