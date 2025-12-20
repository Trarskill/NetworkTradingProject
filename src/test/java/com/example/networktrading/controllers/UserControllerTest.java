package com.example.networktrading.controllers;

import com.example.networktrading.models.User;
import com.example.networktrading.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void testShowUsersList() throws Exception {
        User u1 = new User();
        u1.setId(1L);
        u1.setFirstName("TestUser1");
        u1.setEmail("user1@test.com");
        u1.setRole("ROLE_USER");

        User u2 = new User();
        u2.setId(2L);
        u2.setFirstName("TestUser2");
        u2.setEmail("user2@test.com");
        u2.setRole("ROLE_USER");

        List<User> mockUsers = Arrays.asList(u1, u2);

        given(userService.getAllUsers()).willReturn(mockUsers);

        // Дія та Перевірка
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("users"))
                .andExpect(model().attributeExists("usersList"))
                .andExpect(model().attribute("usersList", mockUsers));
    }
}