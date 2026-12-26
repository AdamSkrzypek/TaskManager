package com.example.taskmanager.web.controller;

import com.example.taskmanager.TestDataFactory;
import com.example.taskmanager.domain.dto.UserDto;
import com.example.taskmanager.domain.dto.UserForm;
import com.example.taskmanager.service.UserService;
import com.example.taskmanager.service.exception.EmailAlreadyExistsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean UserService userService;

    @Test
    void createsUser() throws Exception {
        UUID id = TestDataFactory.USER_ID;
        when(userService.createUser(any(UserForm.class))).thenReturn(TestDataFactory.userDto(id, "person@example.com"));

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("person@example.com"));

        verify(userService).createUser(TestDataFactory.userForm("person@example.com"));
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("email"));
        verifyNoInteractions(userService);
    }

    @Test
    void returnsConflictForDuplicateEmail() throws Exception {
        when(userService.createUser(any(UserForm.class)))
                .thenThrow(new EmailAlreadyExistsException("person@example.com"));

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"person@example.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email person@example.com is already in use."));
    }
}
