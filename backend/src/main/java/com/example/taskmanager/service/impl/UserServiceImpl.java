package com.example.taskmanager.service.impl;

import com.example.taskmanager.domain.dto.UserDto;
import com.example.taskmanager.domain.dto.UserForm;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.UserService;
import com.example.taskmanager.service.exception.EmailAlreadyExistsException;
import com.example.taskmanager.service.exception.UserNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User getUserById(UUID uuid) {
        return userRepository.findById(uuid).orElseThrow(() -> new UserNotFoundException(uuid));
    }

    @Override
    @Transactional
    public UserDto createUser(UserForm userForm) {
        User user = new User(userForm.email());
        try {
            return toUserDto(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }
    }

    private static UserDto toUserDto(User user) {
        return new UserDto(user.getId(), user.getEmail());
    }
}
