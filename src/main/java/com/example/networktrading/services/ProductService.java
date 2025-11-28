package com.example.networktrading.services;


import com.example.networktrading.models.Order;
import com.example.networktrading.models.Product;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;

    public Iterable<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                // Якщо товару немає, Сервіс повертає помилку
                .orElseThrow(() -> new IllegalArgumentException("Invalid product Id:" + id));
    }

    public String deleteProduct(Long id) {
        // Отримуємо список замовлень, де використовується цей товар
        List<Order> productOrders = orderRepository.findByProductId(id);

        // Якщо є замовлення — товар видаляти не можна
        if (!productOrders.isEmpty()) {
            return "Error: Неможливо видалити товар (ID: " + id + "), оскільки він присутній у "
                    + productOrders.size() + " замовленнях.";
        }

        // Якщо товар не використовується — видаляємо
        productRepository.deleteById(id);
        return "Success";
    }

    public void updateProduct(Long id, Product product) {
        product.setId(id);
        productRepository.save(product);
    }
}