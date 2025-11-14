package com.example.networktrading.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.networktrading.Product;
import com.example.networktrading.repositories.ProductRepository;

import com.example.networktrading.Order;
import com.example.networktrading.repositories.OrderRepository;

import java.util.List;

@Controller
public class ProductController {

    // Автоматичне підключення репозиторію товарів
    @Autowired
    private ProductRepository productRepository;

    // Репозиторій замовлень, щоб перевіряти використання товару
    @Autowired
    private OrderRepository orderRepository;


    // Відображення сторінки зі списком товарів
    @GetMapping("/products")
    public String showProductsPage(Model model) {

        // Отримуємо всі товари з бази даних
        Iterable<Product> products = productRepository.findAll();

        // Передаємо список товарів у HTML-шаблон
        model.addAttribute("productsList", products);

        // Створюємо порожній продукт для форми "додавання товару"
        model.addAttribute("newProduct", new Product());

        return "products"; // Повертаємо шаблон products.html
    }

    // Додавання нового товару
    @PostMapping("/add-product")
    public String addProduct(@ModelAttribute Product newProduct) {

        // Збереження нового товару в базу
        productRepository.save(newProduct);

        return "redirect:/products"; // Повернення на сторінку товарів
    }

    // Видалення товару
    @PostMapping("/product/delete/{id}")
    public String deleteProduct(
            @PathVariable("id") Long id,        // Отримуємо ID товару з URL
            RedirectAttributes redirectAttributes) { // Щоб передати повідомлення після redirect

        // Отримуємо список замовлень, де використовується цей товар
        List<Order> productOrders = orderRepository.findByProductId(id);

        // Якщо є замовлення — товар видаляти не можна
        if (!productOrders.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Неможливо видалити товар (ID: " + id + "), оскільки він присутній у "
                            + productOrders.size() + " замовленнях.");

            return "redirect:/products";
        }

        // Якщо товар не використовується — видаляємо
        productRepository.deleteById(id);

        // Повідомлення про успішне видалення
        redirectAttributes.addFlashAttribute("successMessage",
                "Товар (ID: " + id + ") успішно видалено.");

        return "redirect:/products";
    }

    // Відкриття сторінки редагування товару
    @GetMapping("/product/edit/{id}")
    public String showEditProductPage(@PathVariable("id") Long id, Model model) {

        // Шукаємо товар за ID або кидаємо помилку
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid product Id:" + id));

        // Передаємо товар у форму редагування
        model.addAttribute("product", product);

        return "edit/product-edit"; // HTML-сторінка редагування товару
    }

    // Оновлення товару
    @PostMapping("/product/update/{id}")
    public String updateProduct(@PathVariable("id") Long id, @ModelAttribute Product product) {

        // Встановлюємо ID товару (щоб оновити існуючий, а не створити новий)
        product.setId(id);

        // Зберігаємо оновлені дані
        productRepository.save(product);

        return "redirect:/products"; // Назад на сторінку товарів
    }
}
