package com.example.networktrading.services;


import com.example.networktrading.models.Order;
import com.example.networktrading.models.User;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    public Iterable<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                // Якщо користувача немає, Сервіс повертає помилку
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));
    }

    public String createUser(User newUser) {
        // Перевіряємо, чи існує вже користувач з такою email-адресою
        Optional<User> existingUser = userRepository.findByEmail(newUser.getEmail());

        // Якщо email зайнятий — показуємо помилку
        if (existingUser.isPresent()) {
            return "Error: Користувач з поштою '" + newUser.getEmail() + "' вже існує.";
        }

        // Зберігаємо нового користувача в базу
        userRepository.save(newUser);
        return "Success";
    }

    public String deleteUser(Long id) {
        // Отримуємо список замовлень, які оформлені цим користувачем
        List<Order> userOrders = orderRepository.findByUserId(id);

        // Якщо є хоча б одне замовлення — видаляти не можна
        if (!userOrders.isEmpty()) {
            return "Error: Неможливо видалити користувача (ID: " + id + "), оскільки він має "
                    + userOrders.size() + " активних замовлень.";
        }

        // Якщо замовлень немає — видаляємо користувача
        userRepository.deleteById(id);
        return "Success";
    }

    public void updateUser(Long id, User user) {
        user.setId(id);
        userRepository.save(user);
    }
}
