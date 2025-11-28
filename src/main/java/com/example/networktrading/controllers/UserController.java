package com.example.networktrading.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.networktrading.services.UserService;
import com.example.networktrading.models.User;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class UserController {

    // Підключення сервісу користувачів
    @Autowired
    private UserService userService;

    // --- СТОРІНКА ЗІ СПИСКОМ КОРИСТУВАЧІВ ---
    @GetMapping("/users")
    public String showUsersPage(Model model) {
        model.addAttribute("usersList", userService.getAllUsers());

        if (!model.containsAttribute("newUser")) {
            model.addAttribute("newUser", new User());
        }

        return "users";
    }

    // --- ДОДАВАННЯ НОВОГО КОРИСТУВАЧА ---
    @PostMapping("/add-user")
    public String addUser(@ModelAttribute("newUser") User newUser, RedirectAttributes redirectAttributes) {
        // Викликаємо сервіс і отримуємо результат
        String result = userService.createUser(newUser);

        if (result.startsWith("Error")) {
            redirectAttributes.addFlashAttribute("errorMessage", result.replace("Error: ", ""));
            redirectAttributes.addFlashAttribute("newUser", newUser); // Повертаємо дані
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Користувача '" + newUser.getEmail() + "' успішно створено.");
        }

        return "redirect:/users";
    }

    // --- ВИДАЛЕННЯ КОРИСТУВАЧА ---
    @PostMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        // Сервіс вирішує, чи можна видаляти
        String result = userService.deleteUser(id);

        redirectAttributes.addFlashAttribute("successMessage",
                "Користувача (ID: " + id + ") успішно видалено.");

        return "redirect:/users";
    }

    // --- СТОРІНКА РЕДАГУВАННЯ КОРИСТУВАЧА ---
    @GetMapping("/user/edit/{id}")
    public String showEditUserPage(@PathVariable("id") Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        return "edit/user-edit";
    }

    // --- ОНОВЛЕННЯ ДАНИХ КОРИСТУВАЧА ---
    @PostMapping("/user/update/{id}")
    public String updateUser(@PathVariable("id") Long id, @ModelAttribute User user) {
        userService.updateUser(id, user);
        return "redirect:/users";
    }
}
