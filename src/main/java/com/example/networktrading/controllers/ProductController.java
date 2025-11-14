package com.example.networktrading.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable; // <-- ДОДАЙТЕ
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // <-- ДОДАЙТЕ

import com.example.networktrading.Product;
import com.example.networktrading.repositories.ProductRepository;

// Імпортуємо OrderRepository, щоб перевіряти замовлення
import com.example.networktrading.Order;
import com.example.networktrading.repositories.OrderRepository;
import java.util.List; // <-- ДОДАЙТЕ

@Controller
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;


    @GetMapping("/products")
    public String showProductsPage(Model model) {
        Iterable<Product> products = productRepository.findAll();
        model.addAttribute("productsList", products);
        model.addAttribute("newProduct", new Product());
        return "products";
    }

    @PostMapping("/add-product")
    public String addProduct(@ModelAttribute Product newProduct) {
        productRepository.save(newProduct);
        return "redirect:/products";
    }

    @PostMapping("/product/delete/{id}")
    public String deleteProduct(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        List<Order> productOrders = orderRepository.findByProductId(id);

        if (!productOrders.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Неможливо видалити товар (ID: " + id + "), оскільки він присутній у " + productOrders.size() + " замовленнях.");

            return "redirect:/products";
        }

        productRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Товар (ID: " + id + ") успішно видалено.");

        return "redirect:/products";
    }

    @GetMapping("/product/edit/{id}")
    public String showEditProductPage(@PathVariable("id") Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid product Id:" + id));

        model.addAttribute("product", product);

        return "edit/product-edit";
    }

    @PostMapping("/product/update/{id}")
    public String updateProduct(@PathVariable("id") Long id, @ModelAttribute Product product) {
        product.setId(id);
        productRepository.save(product);
        return "redirect:/products";
    }
}