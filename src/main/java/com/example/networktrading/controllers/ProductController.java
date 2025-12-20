package com.example.networktrading.controllers;

import com.example.networktrading.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.networktrading.models.Product;

@Controller
public class ProductController {

    // Підключення сервісу товарів
    @Autowired
    private ProductService productService;


    // Відображення сторінки зі списком товарів
    @GetMapping("/products")
    public String showProductsPage(Model model) {
        // Передаємо список товарів у HTML-шаблон
        model.addAttribute("productsList", productService.getAllProducts());
        return "products";
    }

    // Відкриває сторінку створення
    @GetMapping("/product/new")
    public String showCreateProductPage(Model model) {
        model.addAttribute("newProduct", new Product());
        return "create/create-product";
    }
    // Додавання нового товару
    @PostMapping("/add-product")
    public String addProduct(@ModelAttribute Product newProduct) {
        productService.saveProduct(newProduct);
        return "redirect:/products"; // Повернення на сторінку товарів
    }

    // Видалення товару
    @PostMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

        String result = productService.deleteProduct(id);

        // Повідомлення про успішне видалення
        redirectAttributes.addFlashAttribute("successMessage",
                "Товар (ID: " + id + ") успішно видалено.");

        return "redirect:/products";
    }

    // Відкриття сторінки редагування товару
    @GetMapping("/product/edit/{id}")
    public String showEditProductPage(@PathVariable("id") Long id, Model model) {

        // Шукаємо товар за ID або кидаємо помилку
        Product product = productService.getProductById(id);

        // Передаємо товар у форму редагування
        model.addAttribute("product", product);

        return "edit/product-edit"; // HTML-сторінка редагування товару
    }

    // Оновлення товару
    @PostMapping("/product/update/{id}")
    public String updateProduct(@PathVariable("id") Long id, @ModelAttribute Product product) {
        productService.updateProduct(id, product);
        return "redirect:/products"; // Назад на сторінку товарів
    }
}
