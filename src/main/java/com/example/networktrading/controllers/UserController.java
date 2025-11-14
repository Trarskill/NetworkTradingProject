package com.example.networktrading.controllers;

import com.example.networktrading.Order;
import com.example.networktrading.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.networktrading.User;
import com.example.networktrading.repositories.UserRepository;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class UserController {

    // Автоматично підключаємо репозиторій користувачів
    @Autowired
    private UserRepository userRepository;

    // Потрібно для перевірки замовлень, що належать користувачу
    @Autowired
    private OrderRepository orderRepository;

    // --- СТОРІНКА ЗІ СПИСКОМ КОРИСТУВАЧІВ ---
    @GetMapping("/users")
    public String showUsersPage(Model model) {

        // Отримуємо всіх користувачів із бази
        Iterable<User> users = userRepository.findAll();

        // Додаємо список у модель для відображення на сторінці
        model.addAttribute("usersList", users);

        // Порожній об'єкт User для форми "додати нового користувача"
        model.addAttribute("newUser", new User());

        return "users"; // Повертаємо HTML-шаблон users.html
    }

    // --- ДОДАВАННЯ НОВОГО КОРИСТУВАЧА ---
    @PostMapping("/add-user")
    public String addUser(@ModelAttribute("newUser") User newUser,
                          RedirectAttributes redirectAttributes) {

        // Перевіряємо, чи існує вже користувач з такою email-адресою
        Optional<User> existingUser = userRepository.findByEmail(newUser.getEmail());

        if (existingUser.isPresent()) {

            // Якщо email зайнятий — показуємо помилку
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Користувач з поштою '" + newUser.getEmail() + "' вже існує.");

            // Повертаємо дані, щоб не довелося вводити все заново
            redirectAttributes.addFlashAttribute("newUser", newUser);

            return "redirect:/users";
        }

        // Зберігаємо нового користувача в базу
        userRepository.save(newUser);

        // Повідомлення про успішне створення
        redirectAttributes.addFlashAttribute("successMessage",
                "Користувача '" + newUser.getEmail() + "' успішно створено.");

        return "redirect:/users";
    }

    // --- ВИДАЛЕННЯ КОРИСТУВАЧА ---
    @PostMapping("/user/delete/{id}")
    public String deleteUser(
            @PathVariable("id") Long id, // ID користувача з URL
            RedirectAttributes redirectAttributes) {

        // Отримуємо список замовлень, які оформлені цим користувачем
        List<Order> userOrders = orderRepository.findByUserId(id);

        // Якщо є хоча б одне замовлення — видаляти не можна
        if (!userOrders.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Неможливо видалити користувача (ID: " + id + "), оскільки він має "
                            + userOrders.size() + " активних замовлень.");

            return "redirect:/users";
        }

        // Якщо замовлень немає — видаляємо користувача
        userRepository.deleteById(id);

        redirectAttributes.addFlashAttribute("successMessage",
                "Користувача (ID: " + id + ") успішно видалено.");

        return "redirect:/users";
    }

    // --- СТОРІНКА РЕДАГУВАННЯ КОРИСТУВАЧА ---
    @GetMapping("/user/edit/{id}")
    public String showEditUserPage(@PathVariable("id") Long id, Model model) {

        // Знаходимо користувача або кидаємо помилку, якщо ID неправильний
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));

        // Передаємо користувача у форму редагування
        model.addAttribute("user", user);

        return "edit/user-edit";
    }

    // --- ОНОВЛЕННЯ ДАНИХ КОРИСТУВАЧА ---
    @PostMapping("/user/update/{id}")
    public String updateUser(@PathVariable("id") Long id, @ModelAttribute User user) {

        // Указуємо, що оновлюємо саме цього користувача
        user.setId(id);

        // Зберігаємо оновлений об'єкт у базі
        userRepository.save(user);

        return "redirect:/users";
    }
}
