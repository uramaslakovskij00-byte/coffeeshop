package com.coffeehouse.coffee_shop.controller;

import com.coffeehouse.coffee_shop.model.*;
import com.coffeehouse.coffee_shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class CartController {

    private final OrderService orderService;
    private final UserService userService;
    private final PromoCodeService promoCodeService;
    private final ProductService productService;

    @GetMapping("/cart")
    public String cartPage(Model model) {
        model.addAttribute("products", productService.getAll());
        return "cart";
    }

    @GetMapping("/checkout")
    public String checkoutPage(Model model) {
        return "checkout";
    }

    // AJAX: перевірка промокоду
    @PostMapping("/api/promo/check")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkPromo(
            @RequestParam String code,
            @RequestParam double total) {
        Map<String, Object> response = new HashMap<>();
        try {
            PromoCode promo = promoCodeService.validate(code);
            double discount = total * promo.getDiscountPercent() / 100.0;
            response.put("success", true);
            response.put("discount", promo.getDiscountPercent());
            response.put("discountAmount", String.format("%.2f", discount));
            response.put("newTotal", String.format("%.2f", total - discount));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // AJAX: отримати бали юзера
    @GetMapping("/api/user/points")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserPoints(
            @AuthenticationPrincipal UserDetails userDetails) {
        Map<String, Object> response = new HashMap<>();
        if (userDetails == null) {
            response.put("points", 0);
            return ResponseEntity.ok(response);
        }
        try {
            User user = userService.findByEmail(userDetails.getUsername());
            response.put("points", user.getPoints());
            response.put("maxDiscount", String.format("%.2f", user.getPoints() * 0.1));
        } catch (Exception e) {
            response.put("points", 0);
        }
        return ResponseEntity.ok(response);
    }

    // Оформлення замовлення
    @PostMapping("/checkout")
    public String placeOrder(@RequestParam Map<String, String> params,
                             @RequestParam String deliveryType,
                             @RequestParam(required = false) String address,
                             @RequestParam(required = false) String promoCode,
                             @RequestParam(defaultValue = "0") int usePoints,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model) {
        try {
            User user = userService.findByEmail(userDetails.getUsername());

            Map<Long, Integer> cartItems = new HashMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getKey().startsWith("cart_")) {
                    Long productId = Long.parseLong(entry.getKey().replace("cart_", ""));
                    int qty = Integer.parseInt(entry.getValue());
                    if (qty > 0) cartItems.put(productId, qty);
                }
            }

            if (cartItems.isEmpty()) {
                model.addAttribute("error", "Кошик порожній");
                return "checkout";
            }

            DeliveryType type = DeliveryType.valueOf(deliveryType);
            Order order = orderService.placeOrder(
                    user, cartItems, type, address, promoCode, usePoints);

            return "redirect:/orders/" + order.getId() + "?success=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "checkout";
        }
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        Order order = orderService.findById(id);
        model.addAttribute("order", order);
        return "order-detail";
    }
}
