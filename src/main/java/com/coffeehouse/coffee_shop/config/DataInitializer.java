package com.coffeehouse.coffee_shop.config;

import com.coffeehouse.coffee_shop.model.*;
import com.coffeehouse.coffee_shop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PromotionRepository promotionRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (!userRepository.existsByEmail("admin@coffee.com")) {
            userRepository.save(User.builder()
                    .name("Адмін").email("admin@coffee.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ROLE_ADMIN).points(0).inviteCode("ADMIN001").build());
        }

        if (!userRepository.existsByEmail("user@coffee.com")) {
            userRepository.save(User.builder()
                    .name("Іван Петренко").email("user@coffee.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.ROLE_USER).points(150).inviteCode("USER0001").build());
        }

        if (productRepository.count() == 0) {
            // Кава
            productRepository.save(Product.builder().name("Еспресо")
                    .description("Класичний міцний еспресо — основа всіх кавових напоїв")
                    .price(45.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1510591509098-f4fdc6d0ff04?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Капучино")
                    .description("Еспресо з пишною молочною пінкою — класика кав'ярні")
                    .price(65.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Латте")
                    .description("М'який кавовий напій з великою кількістю молока")
                    .price(70.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1561882468-9110e03e0f78?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Американо")
                    .description("Еспресо розбавлений гарячою водою")
                    .price(50.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1580933073521-dc49ac0d4e6a?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Флет Вайт")
                    .description("Подвійний еспресо з оксамитовим молоком")
                    .price(75.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1577968897966-3d4325b36b61?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Раф")
                    .description("Еспресо, вершки та ванільний цукор — ніжний смак")
                    .price(80.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Мокко")
                    .description("Кава з шоколадом та збитими вершками")
                    .price(85.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1578314675249-a6910f80cc4e?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Холодна кава")
                    .description("Освіжаючий холодний кавовий напій з льодом")
                    .price(75.0).category("Кава")
                    .imageUrl("https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=400")
                    .available(true).build());
            // Десерти
            productRepository.save(Product.builder().name("Тірамісу")
                    .description("Класичний італійський десерт з маскарпоне та еспресо")
                    .price(95.0).category("Десерти")
                    .imageUrl("https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Чізкейк")
                    .description("Ніжний вершковий чізкейк на пісочній основі")
                    .price(85.0).category("Десерти")
                    .imageUrl("https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Круасан")
                    .description("Свіжий масляний круасан — хрусткий зовні та м'який всередині")
                    .price(45.0).category("Десерти")
                    .imageUrl("https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Брауні")
                    .description("Шоколадний брауні з хрусткою скоринкою")
                    .price(65.0).category("Десерти")
                    .imageUrl("https://images.unsplash.com/photo-1564355808539-22fda35bed7e?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Макарон")
                    .description("Французькі тістечка макарон — набір 3 штуки")
                    .price(75.0).category("Десерти")
                    .imageUrl("https://images.unsplash.com/photo-1558326567-98ae2405596b?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Вафлі")
                    .description("Хрусткі вафлі з кленовим сиропом та ягодами")
                    .price(90.0).category("Десерти")
                    .imageUrl("https://images.unsplash.com/photo-1562376552-0d160a2f238d?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Медовик")
                    .description("Традиційний медовий торт з ніжним кремом")
                    .price(80.0).category("Десерти")
                    .imageUrl("https://images.unsplash.com/photo-1586985289688-ca3cf47d3e6e?w=400")
                    .available(true).build());
            // Напої
            productRepository.save(Product.builder().name("Лимонад")
                    .description("Свіжий домашній лимонад з м'ятою та лимоном")
                    .price(55.0).category("Напої")
                    .imageUrl("https://images.unsplash.com/photo-1621263764928-df1444c5e859?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Смузі манго")
                    .description("Густий фруктовий смузі з манго та маракуєю")
                    .price(75.0).category("Напої")
                    .imageUrl("https://images.unsplash.com/photo-1505252585461-04db1eb84625?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Матча латте")
                    .description("Японський зелений чай матча з молоком")
                    .price(80.0).category("Напої")
                    .imageUrl("https://images.unsplash.com/photo-1536256263959-770b48d82b0a?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Гарячий шоколад")
                    .description("Густий бельгійський шоколад зі збитими вершками")
                    .price(70.0).category("Напої")
                    .imageUrl("https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?w=400")
                    .available(true).build());
            productRepository.save(Product.builder().name("Чай з імбиром")
                    .description("Зігріваючий чай з імбиром, медом та лимоном")
                    .price(50.0).category("Напої")
                    .imageUrl("https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400")
                    .available(true).build());
        }

        if (promotionRepository.count() == 0) {
            promotionRepository.save(Promotion.builder()
                    .title("Ранкова знижка 20%")
                    .description("Щоранку з 8:00 до 10:00 знижка 20% на всі напої")
                    .imageUrl("https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=1200")
                    .promoCode("MORNING20").active(true).build());

            promotionRepository.save(Promotion.builder()
                    .title("Знижка на десерти 15%")
                    .description("Спробуй наші десерти зі знижкою 15%")
                    .imageUrl("https://images.unsplash.com/photo-1551024601-bec78aea704b?w=1200")
                    .promoCode("DESSERT15").active(true).build());

            promotionRepository.save(Promotion.builder()
                    .title("Програма лояльності")
                    .description("Накопичуй бали за кожне замовлення. 1 грн = 1 бал, 10 балів = 1 грн знижки")
                    .imageUrl("https://images.unsplash.com/photo-1442512595331-e89e73853f31?w=1200")
                    .promoCode(null).active(true).build());
        }

        if (promoCodeRepository.count() == 0) {
            promoCodeRepository.save(PromoCode.builder()
                    .code("WELCOME10").discountPercent(10)
                    .owner(null).used(false)
                    .expiresAt(LocalDateTime.now().plusDays(30)).build());
            promoCodeRepository.save(PromoCode.builder()
                    .code("MORNING20").discountPercent(20)
                    .owner(null).used(false)
                    .expiresAt(LocalDateTime.now().plusDays(30)).build());
            promoCodeRepository.save(PromoCode.builder()
                    .code("DESSERT15").discountPercent(15)
                    .owner(null).used(false)
                    .expiresAt(LocalDateTime.now().plusDays(30)).build());
        }
    }
}
