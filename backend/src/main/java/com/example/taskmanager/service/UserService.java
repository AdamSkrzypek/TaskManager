package com.example.taskmanager.service;

import com.example.taskmanager.domain.dto.UserForm;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.domain.dto.UserDto;

import java.util.UUID;

public interface UserService {

    User getUserById(UUID uuid);

    UserDto createUser(UserForm userForm);
}
