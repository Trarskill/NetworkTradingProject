package com.example.networktrading.controllers;

import com.example.networktrading.models.Order;
import com.example.networktrading.services.OrderService;
import com.example.networktrading.services.ProductService;
import com.example.networktrading.services.UserService;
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

@Controller
public class OrderController {

    // Логер для запису інформації в консоль (для дебагу)
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    // Використовуємо сервіси інших сутностей для заповнення випадаючих списків
    @Autowired
    private ProductService productService;
    @Autowired
    private UserService userService;

    // Відображення сторінки з усіма замовленнями
    @GetMapping("/orders")
    public String showOrdersPage(Model model) {
        // Передаємо список усіх замовлень у шаблон
        model.addAttribute("ordersList", orderService.getAllOrders());

        // Список товарів і користувачів для вибору у формі
        model.addAttribute("allProducts", productService.getAllProducts());
        model.addAttribute("allUsers", userService.getAllUsers());

        return "orders";
    }

    @GetMapping("/order/new")
    public String showCreateOrderPage(Model model) {
        // Якщо форма ще не існує — створюємо нову порожню
        if (!model.containsAttribute("newOrderForm")) {
            model.addAttribute("newOrderForm", new Order());
        }

        // Потрібні списки для <select>
        model.addAttribute("allProducts", productService.getAllProducts());
        model.addAttribute("allUsers", userService.getAllUsers());

        return "create/create-orders";
    }

    // Обробка створення нового замовлення
    @PostMapping("/add-order")
    public String addOrder(@ModelAttribute("newOrderForm") Order newOrder, RedirectAttributes redirectAttributes) {
        // Викликаємо сервіс для створення замовлення
        String result = orderService.createOrder(
                newOrder.getUserId(),
                newOrder.getProductId(),
                newOrder.getQuantity()
        );

        if (result.startsWith("Error")) {
            redirectAttributes.addFlashAttribute("errorMessage", result.replace("Error: ", ""));
            redirectAttributes.addFlashAttribute("newOrderForm", newOrder);
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Замовлення успішно створено!");
        }

        return "redirect:/orders";
    }

    // Видалення замовлення
    @PostMapping("/order/delete/{id}")
    public String deleteOrder(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        // Викликаємо сервіс для видалення замовлення
        String result = orderService.deleteOrder(id);

        if (result.startsWith("Error")) {
            redirectAttributes.addFlashAttribute("errorMessage", result.replace("Error: ", ""));
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Замовлення видалено, товар повернуто на склад.");
        }

        return "redirect:/orders";
    }

    // Відображення сторінки редагування замовлення
    @GetMapping("/order/edit/{id}")
    public String showEditOrderPage(@PathVariable("id") Long id, Model model) {
        Order order = orderService.getOrderById(id);

        model.addAttribute("order", order);
        model.addAttribute("allProducts", productService.getAllProducts());
        model.addAttribute("allUsers", userService.getAllUsers());

        return "edit/order-edit"; // HTML-сторінка редагування
    }

    // Оновлення замовлення
    @PostMapping("/order/update/{id}")
    public String updateOrder(@PathVariable("id") Long id, @ModelAttribute Order order) {
        orderService.updateOrder(id, order);
        return "redirect:/orders";
    }
}