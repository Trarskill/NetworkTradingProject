package com.example.networktrading.repositories;

import com.example.networktrading.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void testFindByEmail_WhenUserDoesNotExist() {
        // Перевіряємо сценарій, коли шукаємо неіснуючу пошту
        Optional<User> foundUser = userRepository.findByEmail("main@test.com");

        assertFalse(foundUser.isPresent(), "Користувача не повинно існувати");
    }
}