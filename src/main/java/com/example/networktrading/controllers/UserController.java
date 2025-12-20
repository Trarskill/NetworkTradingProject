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
        return "users";
    }

    @GetMapping("/user/new")
    public String showCreateUserPage(Model model) {
        if (!model.containsAttribute("newUser")) {
            model.addAttribute("newUser", new User());
        }
        return "create/create-user";
    }

    // --- ДОДАВАННЯ НОВОГО КОРИСТУВАЧА ---
    @PostMapping("/add-user")
    public String addUser(@ModelAttribute("newUser") User newUser, Model model, RedirectAttributes redirectAttributes) {
        // Викликаємо сервіс і отримуємо результат
        String result = userService.createUser(newUser);

        // Якщо пошта зайнята то повертаємо помилку
        if (result.startsWith("Error")) {
            model.addAttribute("errorMessage", result.replace("Error: ", ""));
            return "create/create-user";
        }

        // Якщо успіх
        redirectAttributes.addFlashAttribute("successMessage", "Користувача '" + newUser.getEmail() + "' успішно створено.");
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
    public String updateUser(@PathVariable("id") Long id, @ModelAttribute User user, Model model, RedirectAttributes redirectAttributes) {
        // Викликаємо сервіс
        String result = userService.updateUser(id, user);
        // Якщо помилка
        if (result.startsWith("Error")) {
            // Передаємо текст помилки
            model.addAttribute("errorMessage", result.replace("Error: ", ""));
            user.setId(id);
            return "edit/user-edit";
        }
        // Якщо пуспіх
        redirectAttributes.addFlashAttribute("successMessage", "Дані користувача оновлено.");
        return "redirect:/users";
    }
}
