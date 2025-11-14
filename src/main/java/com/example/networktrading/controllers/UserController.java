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

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    // --- СТОРІНКА КОРИСТУВАЧІВ ---
    @GetMapping("/users")
    public String showUsersPage(Model model) {
        Iterable<User> users = userRepository.findAll();
        model.addAttribute("usersList", users);
        model.addAttribute("newUser", new User());
        return "users";
    }

    // --- МЕТОД ДЛЯ СТВОРЕННЯ КОРИСТУВАЧА ---
    @PostMapping("/add-user")
    public String addUser(@ModelAttribute("newUser") User newUser,
                          RedirectAttributes redirectAttributes) {

        Optional<User> existingUser = userRepository.findByEmail(newUser.getEmail());

        if (existingUser.isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Користувач з поштою '" + newUser.getEmail() + "' вже існує.");

            redirectAttributes.addFlashAttribute("newUser", newUser);

            return "redirect:/users";
        }

        userRepository.save(newUser);

        redirectAttributes.addFlashAttribute("successMessage",
                "Користувача '" + newUser.getEmail() + "' успішно створено.");

        return "redirect:/users";
    }

    // --- МЕТОД ВИДАЛЕННЯ ---
    @PostMapping("/user/delete/{id}")
    public String deleteUser(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        List<Order> userOrders = orderRepository.findByUserId(id);

        if (!userOrders.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Неможливо видалити користувача (ID: " + id + "), оскільки він має " + userOrders.size() + " активних замовлень.");

            return "redirect:/users";
        }

        userRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Користувача (ID: " + id + ") успішно видалено.");

        return "redirect:/users";
    }

    @GetMapping("/user/edit/{id}")
    public String showEditUserPage(@PathVariable("id") Long id, Model model) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));
        model.addAttribute("user", user);
        return "edit/user-edit";
    }

    @PostMapping("/user/update/{id}")
    public String updateUser(@PathVariable("id") Long id, @ModelAttribute User user) {
        user.setId(id);
        userRepository.save(user);
        return "redirect:/users";
    }
}