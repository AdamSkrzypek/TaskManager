package com.example.taskmanager.service;

import com.example.taskmanager.config.LocalUserProperties;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.exception.LocalUserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LocalUserProvider {

    private final UserRepository userRepository;
    private final LocalUserProperties properties;

    public User getCurrentUser() {
        UUID localUserId = properties.id();
        return userRepository.findById(localUserId)
                .orElseThrow(() -> new LocalUserNotFoundException(localUserId));
    }
}
