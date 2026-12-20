package com.example.taskmanager.service;

import com.example.taskmanager.config.LocalUserProperties;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.exception.LocalUserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalUserProviderTest {

    private static final UUID LOCAL_USER_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");

    @Mock
    private UserRepository userRepository;

    private LocalUserProvider localUserProvider;

    @BeforeEach
    void setUp() {
        localUserProvider = new LocalUserProvider(userRepository, new LocalUserProperties(LOCAL_USER_ID));
    }

    @Test
    void shouldReturnConfiguredLocalUser() {
        User user = new User("local@taskmanager.local");
        when(userRepository.findById(LOCAL_USER_ID)).thenReturn(Optional.of(user));

        assertSame(user, localUserProvider.getCurrentUser());
    }

    @Test
    void shouldThrowWhenConfiguredLocalUserDoesNotExist() {
        when(userRepository.findById(LOCAL_USER_ID)).thenReturn(Optional.empty());

        LocalUserNotFoundException exception = assertThrows(
                LocalUserNotFoundException.class,
                () -> localUserProvider.getCurrentUser()
        );

        assertTrue(exception.getMessage().contains(LOCAL_USER_ID.toString()));
    }
}
