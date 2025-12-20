package com.example.networktrading.services;


import com.example.networktrading.models.Order;
import com.example.networktrading.models.User;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Iterable<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                // Якщо користувача немає, Сервіс повертає помилку
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public String createUser(User newUser) {
        // Перевіряємо, чи існує вже користувач з такою email-адресою
        Optional<User> existingUser = userRepository.findByEmail(newUser.getEmail());

        // Якщо email зайнятий — показуємо помилку
        if (existingUser.isPresent()) {
            return "Error: Користувач з поштою '" + newUser.getEmail() + "' вже існує.";
        }

        // ХЕШУВАННЯ: Беремо "сирий" пароль, шифруємо і кладемо назад
        String rawPassword = newUser.getPasswordHash();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        newUser.setPasswordHash(encodedPassword);

        // За замовчуванням ставимо ROLE_USER
        newUser.setRole("ROLE_USER");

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

    public String updateUser(Long id, User userFromForm) {
        // Шукаємо, чи є хтось із такою поштою
        Optional<User> existingUser = userRepository.findByEmail(userFromForm.getEmail());

        // Якщо так
        if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
            return "Error: Пошта '" + userFromForm.getEmail() + "' вже зайнята іншим користувачем.";
        }

        // Знаходимо старого користувача в базі (UserFromDb)
        User userFromDb = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));

        // Оновлюємо звичайні текстові поля даними з форми
        userFromDb.setFirstName(userFromForm.getFirstName());
        userFromDb.setLastName(userFromForm.getLastName());
        userFromDb.setEmail(userFromForm.getEmail());
        userFromDb.setRole(userFromForm.getRole());

        // Перевіряємо, чи ввів щось адміністратор у поле "Новий пароль"
        if (userFromForm.getNewPassword() != null && !userFromForm.getNewPassword().isEmpty()) {
            // Якщо так — шифруємо новий пароль і записуємо в базу
            String encoded = passwordEncoder.encode(userFromForm.getNewPassword());
            userFromDb.setPasswordHash(encoded);
        }
        // Якщо поле пусте — ми просто пропускаємо цей крок, і старий пароль залишається без змін

        // Зберігаємо оновленого користувача назад у базу
        userRepository.save(userFromDb);
        return "Success";
    }
}
