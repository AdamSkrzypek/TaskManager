package com.example.taskmanager.domain.dto;

import com.example.taskmanager.domain.entity.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskForm(
        @NotBlank(message = "title must not be blank")
        @Size(min = 3, max = 120, message = "title must contain at least 3 chars and not more than 120")
        String title,
        @Size(max = 2000, message = "description must contain max 2000 chars")
        String description,
        TaskPriority priority,
        LocalDate dueDate
) {
}
