package com.example.taskmanager.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserForm(
        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be valid")
        @Size(max = 254, message = "email must contain max 254 chars")
        String email
) { }
