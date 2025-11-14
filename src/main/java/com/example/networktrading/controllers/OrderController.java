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

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/orders")
    public String showOrdersPage(Model model) {
        model.addAttribute("ordersList", orderRepository.findAll());

        model.addAttribute("allProducts", productRepository.findAll());
        model.addAttribute("allUsers", userRepository.findAll());

        if (!model.containsAttribute("newOrderForm")) {

            model.addAttribute("newOrderForm", new Order());
        }

        return "orders";
    }

    @PostMapping("/add-order")
    public String addOrder(
            @ModelAttribute("newOrderForm") Order newOrder,
            RedirectAttributes redirectAttributes) {

        Optional<User> userOptional = userRepository.findById(newOrder.getUserId());
        if (userOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Обраного користувача не знайдено.");
            redirectAttributes.addFlashAttribute("newOrderForm", newOrder);
            return "redirect:/orders";
        }

        Optional<Product> productOptional = productRepository.findById(newOrder.getProductId());
        if (productOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Обраний товар не знайдено.");
            redirectAttributes.addFlashAttribute("newOrderForm", newOrder);
            return "redirect:/orders";
        }

        User user = userOptional.get();
        Product product = productOptional.get();

        if (product.getStockQuantity() < newOrder.getQuantity()) {
            redirectAttributes.addFlashAttribute("errorMessage", "На складі недостатньо товару '" + product.getName() + "'. Залишилось: " + product.getStockQuantity());
            redirectAttributes.addFlashAttribute("newOrderForm", newOrder);
            return "redirect:/orders";
        }

        product.setStockQuantity(product.getStockQuantity() - newOrder.getQuantity());
        productRepository.save(product);

        newOrder.setTotalPrice(product.getPrice() * newOrder.getQuantity());
        newOrder.setStatus("В обробці");

        orderRepository.save(newOrder);

        log.info("Створено нове замовлення для користувача {}", user.getEmail());
        redirectAttributes.addFlashAttribute("successMessage", "Замовлення успішно створено!");

        return "redirect:/orders";
    }

    @PostMapping("/order/delete/{id}")
    public String deleteOrder(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        Optional<Order> orderOpt = orderRepository.findById(id);

        if (orderOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Помилка: Замовлення " + id + " не знайдено.");
            return "redirect:/orders";
        }

        Order order = orderOpt.get();

        Optional<Product> productOpt = productRepository.findById(order.getProductId());
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setStockQuantity(product.getStockQuantity() + order.getQuantity());
            productRepository.save(product);
        }

        orderRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Замовлення " + id + " успішно видалено. Товар повернуто на склад.");

        return "redirect:/orders";
    }

    @GetMapping("/order/edit/{id}")
    public String showEditOrderPage(@PathVariable("id") Long id, Model model) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid order Id:" + id));

        model.addAttribute("order", order);
        model.addAttribute("allProducts", productRepository.findAll());
        model.addAttribute("allUsers", userRepository.findAll());

        return "edit/order-edit";
    }

    @PostMapping("/order/update/{id}")
    public String updateOrder(@PathVariable("id") Long id, @ModelAttribute Order order) {
        order.setId(id);

        Product product = productRepository.findById(order.getProductId()).orElseThrow();

        order.setTotalPrice(product.getPrice() * order.getQuantity());

        if (order.getStatus() == null || order.getStatus().isEmpty()) {
            order.setStatus("В обробці");
        }

        orderRepository.save(order);
        return "redirect:/orders";
    }
}