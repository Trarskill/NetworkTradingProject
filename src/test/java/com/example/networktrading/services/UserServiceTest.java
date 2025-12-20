package com.example.networktrading.services;

import com.example.networktrading.models.User;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private UserService userService;

    @Test
    void testCreateUser_HashesPasswordAndSetsDefaultRole() {
        String rawPassword = "mySecretPassword";

        User newUser = new User();
        newUser.setEmail("newuser@test.com");
        newUser.setPasswordHash(rawPassword);
        newUser.setFirstName("Test");
        newUser.setLastName("User");

        when(userRepository.findByEmail(newUser.getEmail())).thenReturn(Optional.empty());

        String result = userService.createUser(newUser);

        assertEquals("Success", result);

        verify(userRepository).save(argThat(savedUser -> {
            boolean passwordChanged = !rawPassword.equals(savedUser.getPasswordHash());

            boolean hashIsValid = passwordEncoder.matches(rawPassword, savedUser.getPasswordHash());

            boolean roleIsUser = "ROLE_USER".equals(savedUser.getRole());

            // Якщо всі умови True — тест пройдено
            return passwordChanged && hashIsValid && roleIsUser;
        }));
    }
}