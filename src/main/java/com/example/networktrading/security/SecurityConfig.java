package com.example.networktrading.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

// Позначає, що це клас конфігурації Spring
@Configuration
// Вмикає Spring Security у проєкті
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Вимикаємо CSRF-захист.
                // Це роблять у простих проєктах або при роботі з формами без токенів.
                .csrf(csrf -> csrf.disable())

                // Налаштовуємо доступ до сторінок
                .authorizeHttpRequests(authorize -> authorize

                        // Перелік URL, які доступні без авторизації (public)
                        .requestMatchers("/", "/add-product", "/add-user", "/add-order", "/login",
                                "/css/**", "/js/**", "/images/**", "/static/**", "/users", "/orders",
                                "/products", "/product/delete/**",
                                "/user/delete/**",
                                "/order/delete/**",
                                "/product/edit/**", "/product/update/**",
                                "/user/edit/**", "/user/update/**",
                                "/order/edit/**", "/order/update/**"
                        ).permitAll()

                        // Усі інші запити повинні бути авторизовані
                        .anyRequest().authenticated()
                )

                // Налаштування сторінки логіну
                .formLogin(form -> form
                        .loginPage("/login")   // Вказуємо власну сторінку логіну
                        .permitAll()           // Дозволяємо заходити на неї без авторизації
                )

                // Налаштування виходу з акаунта (logout)
                .logout(logout -> logout.permitAll());

        // Створюємо й повертаємо готовий SecurityFilterChain
        return http.build();
    }
}
