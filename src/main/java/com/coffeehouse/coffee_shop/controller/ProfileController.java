package com.coffeehouse.coffee_shop.controller;

import com.coffeehouse.coffee_shop.model.User;
import com.coffeehouse.coffee_shop.repository.LoyaltyTransactionRepository;
import com.coffeehouse.coffee_shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final OrderService orderService;
    private final PromoCodeService promoCodeService;
    private final LoyaltyTransactionRepository loyaltyRepo;

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails,
                          Model model) {
        User user = userService.findByEmail(userDetails.getUsername());

        model.addAttribute("user", user);
        model.addAttribute("orders", orderService.getUserOrders(user));
        model.addAttribute("promoCodes", promoCodeService.getUserPromoCodes(user));
        model.addAttribute("loyaltyHistory", loyaltyRepo.findByUserOrderByCreatedAtDesc(user));

        // Генерація invite посилання
        String inviteLink = "http://localhost:8080/register?ref=" + user.getInviteCode();
        model.addAttribute("inviteLink", inviteLink);

        return "profile";
    }
}