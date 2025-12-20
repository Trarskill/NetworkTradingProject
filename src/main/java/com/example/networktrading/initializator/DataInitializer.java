package com.example.networktrading.initializator;

import com.example.networktrading.models.Order;
import com.example.networktrading.models.Product;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.repositories.ProductRepository;
import com.example.networktrading.models.User;
import com.example.networktrading.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

// @Component каже Spring, що це керований клас (бін)
@Component
public class DataInitializer implements CommandLineRunner {

    // Створюємо логгер, щоб бачити, що відбувається в консолі
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    // "Підключаємо" всі репозиторії, які нам потрібні
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    // Підключаємо шифрувальник
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Цей метод автоматично виконається ПІСЛЯ запуску програми
    @Override
    public void run(String... args) throws Exception {
        log.info("Запуск iнiцiалiзацiї даних...");

        // --- Ініціалізація Продуктів ---
        if (productRepository.count() == 0) {
            log.info("Таблиця 'products' порожня. Додаємо тестовi данi...");

            // Створюємо нові об'єкти Product
            Product p1 = new Product();
            p1.setName("Ноутбук Dell XPS 15");
            p1.setDescription("Потужний ноутбук для роботи");
            p1.setPrice(65000.00);
            p1.setStockQuantity(10);

            Product p2 = new Product();
            p2.setName("Смартфон Google Pixel 8");
            p2.setDescription("Телефон з найкращою камерою");
            p2.setPrice(32000.00);
            p2.setStockQuantity(25);

            Product p3 = new Product();
            p3.setName("Механічна клавіатура Keychron K2");
            p3.setDescription("Бездротова 75% клавіатура");
            p3.setPrice(4500.00);
            p3.setStockQuantity(30);

            Product p4 = new Product();
            p4.setName("Монітор LG UltraGear 27\"");
            p4.setDescription("Ігровий монітор, 144Hz, IPS");
            p4.setPrice(11200.00);
            p4.setStockQuantity(15);

            Product p5 = new Product();
            p5.setName("SSD Samsung 980 Pro 1TB");
            p5.setDescription("NVMe M.2 накопичувач, Gen4");
            p5.setPrice(5300.00);
            p5.setStockQuantity(50);

            // Зберігаємо їх у БД
            productRepository.save(p1);
            productRepository.save(p2);
            productRepository.save(p3);
            productRepository.save(p4);
            productRepository.save(p5);

            log.info("... {} продукт(iв) додано.", productRepository.count());
        } else {
            log.info("Таблиця 'products' вже мiстить данi. Iнiцiалiзацiя не потрiбна.");
        }

        // --- Ініціалізація Користувачів ---
        if (userRepository.count() == 0) {
            log.info("Таблиця 'users' порожня. Додаємо тестових користувачiв...");

            User u1 = new User();
            u1.setFirstName("Іван");
            u1.setLastName("Килим");
            u1.setEmail("ivan@example.com");
            u1.setPasswordHash(passwordEncoder.encode("password123"));
            u1.setRole("ROLE_USER");

            User u2 = new User();
            u2.setFirstName("Анатолій");
            u2.setLastName("Жарій");
            u2.setEmail("anatoly@example.com");
            u2.setPasswordHash(passwordEncoder.encode("password456"));
            u2.setRole("ROLE_USER");

            userRepository.save(u1);
            userRepository.save(u2);

            User admin = new User();
            admin.setFirstName("Адмін");
            admin.setLastName("Аккаунт");
            admin.setEmail("admin@example.com");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");

            userRepository.save(admin);

            log.info("... {} користувач(iв) додано.", userRepository.count());
        } else {
            log.info("Таблиця 'users' вже мiстить даї. Iнiцiалiзацiя не потрiбна.");
        }

        // --- Ініціалізація Замовлень ---
        if (orderRepository.count() == 0) {
            log.info("Таблиця 'orders' порожня. Додаємо тестовi замовлення...");

            // 1. Знаходимо користувачів (нам потрібні їхні ID)
            User ivan = userRepository.findByEmail("ivan@example.com").orElse(null);
            User anatoly = userRepository.findByEmail("anatoly@example.com").orElse(null);

            // 2. Отримуємо список всіх продуктів
            List<Product> products = (List<Product>) productRepository.findAll();

            // Переконуємося, що дані є, перед тим як створювати замовлення
            if (ivan != null && anatoly != null && products.size() >= 4) {
                Product laptop = products.get(0);
                Product pixel = products.get(1);
                Product keyboard = products.get(2);
                Product monitor = products.get(3);

                // === Замовлення для Івана ===
                Order o1 = new Order();
                o1.setUserId(ivan.getId());
                o1.setProductId(laptop.getId());
                o1.setQuantity(1);
                o1.setTotalPrice(laptop.getPrice() * 1);
                o1.setStatus("Нове");

                Order o2 = new Order();
                o2.setUserId(ivan.getId());
                o2.setProductId(keyboard.getId());
                o2.setQuantity(2);
                o2.setTotalPrice(keyboard.getPrice() * 2);
                o2.setStatus("В обробці");

                // === Замовлення для Анатолія ===
                Order o3 = new Order();
                o3.setUserId(anatoly.getId());
                o3.setProductId(pixel.getId());
                o3.setQuantity(1);
                o3.setTotalPrice(pixel.getPrice() * 1);
                o3.setStatus("Відправлено");

                Order o4 = new Order();
                o4.setUserId(anatoly.getId());
                o4.setProductId(monitor.getId());
                o4.setQuantity(1);
                o4.setTotalPrice(monitor.getPrice() * 1);
                o4.setStatus("Доставлено");

                orderRepository.save(o1);
                orderRepository.save(o2);
                orderRepository.save(o3);
                orderRepository.save(o4);

                log.info("... 4 замовлення додано.");
            } else {
                log.warn("Не вдалося створити замовлення: не знайдено користувачiв або продуктiв.");
            }
        } else {
            log.info("Таблиця 'orders' вже мiстить данi.");
        }
    }
}
