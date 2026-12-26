package com.example.taskmanager.service;

import com.example.taskmanager.TestDataFactory;
import com.example.taskmanager.domain.dto.UserDto;
import com.example.taskmanager.domain.dto.UserForm;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.impl.UserServiceImpl;
import com.example.taskmanager.service.exception.EmailAlreadyExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createsUserAndNormalizesEmail() {
        UserForm form = TestDataFactory.userForm(" Person@Example.com ");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDto result = userService.createUser(form);

        assertNotNull(result.id());
        assertEquals("person@example.com", result.email());
        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void rejectsDuplicateEmailWithoutSaving() {
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("unique email constraint"));

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.createUser(TestDataFactory.userForm("Person@Example.com")));
        verify(userRepository).saveAndFlush(any(User.class));
    }
}
