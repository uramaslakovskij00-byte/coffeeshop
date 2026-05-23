package com.coffeehouse.coffee_shop.controller;

import com.coffeehouse.coffee_shop.model.*;
import com.coffeehouse.coffee_shop.repository.OrderItemRepository;
import com.coffeehouse.coffee_shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;
    private final PromotionService promotionService;
    private final PromoCodeService promoCodeService;
    private final OrderItemRepository orderItemRepository;
    private final CommentService commentService;

    @GetMapping
    public String adminHome(Model model) {
        model.addAttribute("todayOrders", orderService.getTodayOrders());
        model.addAttribute("todayRevenue", orderService.getTodayRevenue());
        model.addAttribute("todayCount", orderService.getTodayOrderCount());
        model.addAttribute("topProducts", orderItemRepository.findTopProducts());
        model.addAttribute("recentComments", commentService.getRecent(5));
        return "admin/dashboard";
    }

    //Товари
    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.getAll());
        model.addAttribute("product", new Product());
        return "admin/products";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product) {
        productService.save(product);
        return "redirect:/admin/products";
    }

    @GetMapping("/products/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("products", productService.getAll());
        return "admin/products";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/admin/products";
    }

    //Замовлення
    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAll());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.updateStatus(id, status);
        return "redirect:/admin/orders";
    }

    //Акції
    @GetMapping("/promotions")
    public String promotions(Model model) {
        model.addAttribute("promotions", promotionService.getAll());
        model.addAttribute("promotion", new Promotion());
        return "admin/promotions";
    }

    @GetMapping("/promotions/edit/{id}")
    public String editPromotion(@PathVariable Long id, Model model) {
        model.addAttribute("promotion", promotionService.findById(id));
        model.addAttribute("promotions", promotionService.getAll());
        return "admin/promotions";
    }

    @PostMapping("/promotions/save")
    public String savePromotion(
            @ModelAttribute Promotion promotion,
            @RequestParam(defaultValue = "10") int promoDiscount,
            @RequestParam(defaultValue = "30") int promoDays) {

        // Якщо код введено — зберегти в БД як PromoCode
        if (promotion.getPromoCode() != null && !promotion.getPromoCode().trim().isEmpty()) {
            promoCodeService.generateForPromotion(
                    promotion.getPromoCode().trim().toUpperCase(),
                    promoDiscount, promoDays);
            promotion.setPromoCode(promotion.getPromoCode().trim().toUpperCase());
        }

        if (promotion.getId() != null) {
            promotionService.update(promotion.getId(), promotion);
        } else {
            promotionService.save(promotion);
        }
        return "redirect:/admin/promotions";
    }

    @GetMapping("/promotions/delete/{id}")
    public String deletePromotion(@PathVariable Long id) {
        promotionService.delete(id);
        return "redirect:/admin/promotions";
    }

    // Промокоди
    @GetMapping("/promocodes")
    public String promoCodes(Model model) {
        model.addAttribute("promoCodes", promoCodeService.getAll());
        return "admin/promocodes";
    }

    @PostMapping("/promocodes/generate")
    public String generatePromo(@RequestParam int discountPercent,
                                @RequestParam int daysValid) {
        promoCodeService.generateAdminPromo(discountPercent, daysValid);
        return "redirect:/admin/promocodes";
    }

    //Коментарі
    @GetMapping("/comments")
    public String comments(Model model) {
        model.addAttribute("comments", commentService.getAll());
        return "admin/comments";
    }

    @GetMapping("/comments/delete/{id}")
    public String deleteComment(@PathVariable Long id) {
        commentService.delete(id);
        return "redirect:/admin/comments";
    }
}
