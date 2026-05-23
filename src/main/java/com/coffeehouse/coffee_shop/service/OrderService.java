package com.coffeehouse.coffee_shop.service;

import com.coffeehouse.coffee_shop.model.*;
import com.coffeehouse.coffee_shop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final PromoCodeService promoCodeService;
    private final UserService userService;

    public Order placeOrder(User user,
                            Map<Long, Integer> cartItems,
                            DeliveryType deliveryType,
                            String address,
                            String promoCode,
                            int usePoints) {

        List<OrderItem> items = new ArrayList<>();
        double total = 0;

        for (Map.Entry<Long, Integer> entry : cartItems.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new RuntimeException("Товар не знайдено"));
            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(entry.getValue())
                    .price(product.getPrice())
                    .build();
            items.add(item);
            total += product.getPrice() * entry.getValue();
        }

        double discount = 0;

        // Промокод
        if (promoCode != null && !promoCode.isEmpty()) {
            try {
                PromoCode promo = promoCodeService.validate(promoCode);
                discount += total * promo.getDiscountPercent() / 100.0;
                promoCodeService.markAsUsed(promoCode);
            } catch (Exception e) {
                throw new RuntimeException("Помилка промокоду: " + e.getMessage());
            }
        }

        // Бали
        int pointsUsed = 0;
        if (usePoints > 0 && user.getPoints() >= usePoints) {
            double pointsDiscount = usePoints * 0.1;
            discount += pointsDiscount;
            pointsUsed = usePoints;
            userService.spendPoints(user, pointsUsed, "Оплата балами за замовлення");
        }

        double finalTotal = Math.max(0, total - discount);

        Order order = Order.builder()
                .user(user)
                .deliveryType(deliveryType)
                .address(address)
                .status(OrderStatus.PENDING)
                .totalPrice(finalTotal)
                .promoCodeUsed((promoCode != null && !promoCode.isEmpty()) ? promoCode : null)
                .discountAmount(discount)
                .pointsUsed(pointsUsed)
                .build();

        orderRepository.save(order);

        for (OrderItem item : items) {
            item.setOrder(order);
            orderItemRepository.save(item);
        }
        order.setItems(items);

        // Нараховуємо бали
        int pointsEarned = (int) finalTotal;
        userService.addPoints(user, pointsEarned, "Замовлення #" + order.getId());

        return order;
    }

    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Order> getTodayOrders() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        return orderRepository.findOrdersBetween(start, start.plusDays(1));
    }

    public double getTodayRevenue() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        Double revenue = orderRepository.sumRevenuesBetween(start, start.plusDays(1));
        return revenue != null ? revenue : 0;
    }

    public long getTodayOrderCount() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        Long count = orderRepository.countOrdersBetween(start, start.plusDays(1));
        return count != null ? count : 0;
    }

    public List<Order> getAll() { return orderRepository.findAll(); }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Замовлення не знайдено"));
    }

    public void updateStatus(Long id, OrderStatus status) {
        Order order = findById(id);
        order.setStatus(status);
        orderRepository.save(order);
    }
}
