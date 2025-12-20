package com.example.networktrading.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {
    // Сторінка входу
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

}