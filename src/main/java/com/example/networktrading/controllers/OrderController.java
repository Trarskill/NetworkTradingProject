package com.example.networktrading.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

import com.example.networktrading.Order;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.Product;
import com.example.networktrading.repositories.ProductRepository;
import com.example.networktrading.User;
import com.example.networktrading.repositories.UserRepository;

@Controller
public class OrderController {

    // Логер для запису інформації в консоль (для дебагу)
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    // Підключення до бази даних через Spring (репозиторії)
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    // Відображення сторінки з усіма замовленнями
    @GetMapping("/orders")
    public String showOrdersPage(Model model) {
        // Передаємо список усіх замовлень у шаблон
        model.addAttribute("ordersList", orderRepository.findAll());

        // Список товарів і користувачів для вибору у формі
        model.addAttribute("allProducts", productRepository.findAll());
        model.addAttribute("allUsers", userRepository.findAll());

        // Якщо форма ще не існує — створюємо нову порожню
        if (!model.containsAttribute("newOrderForm")) {
            model.addAttribute("newOrderForm", new Order());
        }

        return "orders"; // Повертаємо HTML-шаблон "orders.html"
    }

    // Обробка створення нового замовлення
    @PostMapping("/add-order")
    public String addOrder(
            @ModelAttribute("newOrderForm") Order newOrder,
            RedirectAttributes redirectAttributes) {

        // Перевіряємо чи існує користувач
        Optional<User> userOptional = userRepository.findById(newOrder.getUserId());
        if (userOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Обраного користувача не знайдено.");
            redirectAttributes.addFlashAttribute("newOrderForm", newOrder);
            return "redirect:/orders";
        }

        // Перевіряємо чи існує товар
        Optional<Product> productOptional = productRepository.findById(newOrder.getProductId());
        if (productOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Обраний товар не знайдено.");
            redirectAttributes.addFlashAttribute("newOrderForm", newOrder);
            return "redirect:/orders";
        }

        // Отримуємо товар і користувача зі знайдених
        User user = userOptional.get();
        Product product = productOptional.get();

        // Перевірка чи вистачає товару на складі
        if (product.getStockQuantity() < newOrder.getQuantity()) {
            redirectAttributes.addFlashAttribute("errorMessage", "На складі недостатньо товару '" + product.getName() + "'. Залишилось: " + product.getStockQuantity());
            redirectAttributes.addFlashAttribute("newOrderForm", newOrder);
            return "redirect:/orders";
        }

        // Зменшуємо кількість товару на складі
        product.setStockQuantity(product.getStockQuantity() - newOrder.getQuantity());
        productRepository.save(product);

        // Розрахунок загальної вартості замовлення
        newOrder.setTotalPrice(product.getPrice() * newOrder.getQuantity());

        // Встановлюємо стартовий статус замовлення
        newOrder.setStatus("В обробці");

        // Зберігаємо нове замовлення
        orderRepository.save(newOrder);

        log.info("Створено нове замовлення для користувача {}", user.getEmail());
        redirectAttributes.addFlashAttribute("successMessage", "Замовлення успішно створено!");

        return "redirect:/orders";
    }

    // Видалення замовлення
    @PostMapping("/order/delete/{id}")
    public String deleteOrder(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        // Шукаємо замовлення
        Optional<Order> orderOpt = orderRepository.findById(id);

        // Якщо такого немає — помилка
        if (orderOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Помилка: Замовлення " + id + " не знайдено.");
            return "redirect:/orders";
        }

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
        redirectAttributes.addFlashAttribute("successMessage", "Замовлення " + id + " успішно видалено. Товар повернуто на склад.");

        return "redirect:/orders";
    }

    // Відображення сторінки редагування замовлення
    @GetMapping("/order/edit/{id}")
    public String showEditOrderPage(@PathVariable("id") Long id, Model model) {
        // Шукаємо замовлення або кидаємо помилку
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid order Id:" + id));

        model.addAttribute("order", order);
        model.addAttribute("allProducts", productRepository.findAll());
        model.addAttribute("allUsers", userRepository.findAll());

        return "edit/order-edit"; // HTML-сторінка редагування
    }

    // Оновлення замовлення
    @PostMapping("/order/update/{id}")
    public String updateOrder(@PathVariable("id") Long id, @ModelAttribute Order order) {
        // Фіксуємо ID, щоб оновити існуюче замовлення
        order.setId(id);

        // Перевіряємо і дістаємо товар
        Product product = productRepository.findById(order.getProductId()).orElseThrow();

        // Перераховуємо загальну ціну
        order.setTotalPrice(product.getPrice() * order.getQuantity());

        // Якщо статус не вказано — ставимо стандартний
        if (order.getStatus() == null || order.getStatus().isEmpty()) {
            order.setStatus("В обробці");
        }

        // Зберігаємо оновлене замовлення
        orderRepository.save(order);
        return "redirect:/orders";
    }
}
