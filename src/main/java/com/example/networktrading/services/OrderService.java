package com.example.networktrading.services;

import com.example.networktrading.models.Order;
import com.example.networktrading.models.Product;
import com.example.networktrading.models.User;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.repositories.ProductRepository;
import com.example.networktrading.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    public Iterable<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid order Id:" + id));
    }

    @Transactional
    public String createOrder(Long userId, Long productId, Integer quantity) {
        // Перевіряємо чи існує користувач
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return "Error: Користувача не знайдено.";

        // Перевіряємо чи існує товар
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) return "Error: Товар не знайдено.";

        Product product = productOpt.get();

        // Перевірка чи вистачає товару на складі
        if (product.getStockQuantity() < quantity) {
            return "Error: Недостатньо товару '" + product.getName() + "' на складі. Залишилось: " + product.getStockQuantity();
        }

        // Зменшуємо кількість товару на складі
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        // Створення та розрахунки замовлення
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setTotalPrice(product.getPrice() * quantity);
        order.setStatus("В обробці");

        // Зберігаємо нове замовлення
        orderRepository.save(order);

        return "Success";
    }

    @Transactional
    public String deleteOrder(Long id) {

        // Шукаємо замовлення
        Optional<Order> orderOpt = orderRepository.findById(id);

        // Якщо такого немає — помилка
        if (orderOpt.isEmpty()) return "Error: Замовлення " + id + " не знайдено.";

        Order order = orderOpt.get();

        // Повертаємо товар назад на склад (якщо він існує)
        Optional<Product> productOpt = productRepository.findById(order.getProductId());
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setStockQuantity(product.getStockQuantity() + order.getQuantity());
            productRepository.save(product);
        }

        // Видаляємо замовлення
        orderRepository.deleteById(id);
        return "Success";
    }

    @Transactional
    public void updateOrder(Long id, Order updatedOrder) {
        // Фіксуємо ID, щоб оновити існуюче замовлення
        updatedOrder.setId(id);

        // Перевіряємо і дістаємо товар
        Product product = productRepository.findById(updatedOrder.getProductId()).orElseThrow();

        // Перераховуємо загальну ціну
        updatedOrder.setTotalPrice(product.getPrice() * updatedOrder.getQuantity());

        // Якщо статус не вказано — ставимо стандартний
        if (updatedOrder.getStatus() == null || updatedOrder.getStatus().isEmpty()) {
            updatedOrder.setStatus("В обробці");
        }

        // Зберігаємо оновлене замовлення
        orderRepository.save(updatedOrder);
    }
}
