package com.example.networktrading.initializator;

import com.example.networktrading.models.Product;
import com.example.networktrading.repositories.ProductRepository;
import com.example.networktrading.models.User;
import com.example.networktrading.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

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

    // Цей метод автоматично виконається ПІСЛЯ запуску програми
    @Override
    public void run(String... args) throws Exception {
        log.info("Запуск iнiцiалiзацiї даних...");

        // --- 1. Ініціалізація Продуктів ---
        // Перевіряємо, чи таблиця продуктів ПОРОЖНЯ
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

        // --- 2. Ініціалізація Користувачів ---
        // Перевіряємо, чи таблиця користувачів ПОРОЖНЯ
        if (userRepository.count() == 0) {
            log.info("Таблиця 'users' порожня. Додаємо тестових користувачiв...");

            User u1 = new User();
            u1.setFirstName("Іван");
            u1.setLastName("Килим");
            u1.setEmail("ivan@example.com");
            // ВАЖЛИВО: На практиці тут має бути хеш паролю!
            u1.setPasswordHash("password123");

            User u2 = new User();
            u2.setFirstName("Анатолій");
            u2.setLastName("Жарій");
            u2.setEmail("anatoly@example.com");
            u2.setPasswordHash("password456");

            // Зберігаємо їх у БД
            userRepository.save(u1);
            userRepository.save(u2);

            log.info("... {} користувач(iв) додано.", userRepository.count());
        } else {
            log.info("Таблиця 'users' вже мiстить даї. Iнiцiалiзацiя не потрiбна.");
        }
    }
}
