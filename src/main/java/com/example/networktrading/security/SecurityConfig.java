package com.example.networktrading.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(authorize -> authorize

                        .requestMatchers("/", "/add-product", "/add-user", "/add-order", "/login",
                                "/css/**", "/js/**", "/images/**", "/static/**", "/users", "/orders",
                                "/products", "/product/delete/**",
                                "/user/delete/**",
                                "/order/delete/**",
                                "/product/edit/**", "/product/update/**",
                                "/user/edit/**", "/user/update/**",
                                "/order/edit/**", "/order/update/**").permitAll()

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                )
                .logout(logout -> logout.permitAll());

        return http.build();
    }
}