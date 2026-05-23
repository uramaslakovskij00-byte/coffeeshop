package com.coffeehouse.coffee_shop.service;

import com.coffeehouse.coffee_shop.model.*;
import com.coffeehouse.coffee_shop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final LoyaltyTransactionRepository loyaltyRepo;
    private final PasswordEncoder passwordEncoder;

    public User register(String name, String email, String password, String refCode) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email вже використовується");
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.ROLE_USER)
                .points(0)
                .inviteCode(generateUniqueInviteCode())
                .invitedBy(refCode)
                .build();

        userRepository.save(user);

        if (refCode != null && !refCode.isEmpty()) {
            userRepository.findByInviteCode(refCode).ifPresent(inviter -> {
                addPoints(inviter, 50, "Запрошення друга");
                addPoints(user, 25, "Реєстрація за запрошенням");
            });
        }

        return user;
    }

    // Нарахування балів
    public void addPoints(User user, int points, String reason) {
        user.setPoints(user.getPoints() + points);
        userRepository.save(user);
        loyaltyRepo.save(LoyaltyTransaction.builder()
                .user(user).points(points).reason(reason).build());
    }

    // Списання балів
    public void spendPoints(User user, int points, String reason) {
        if (user.getPoints() < points) {
            throw new RuntimeException("Недостатньо балів");
        }
        user.setPoints(user.getPoints() - points);
        userRepository.save(user);
        loyaltyRepo.save(LoyaltyTransaction.builder()
                .user(user).points(-points).reason(reason).build());
    }

    private String generateUniqueInviteCode() {
        String code;
        do {
            code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (userRepository.findByInviteCode(code).isPresent());
        return code;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Юзера не знайдено"));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Юзера не знайдено"));
    }
}
