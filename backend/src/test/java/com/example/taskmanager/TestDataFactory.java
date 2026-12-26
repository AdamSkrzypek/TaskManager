package com.example.taskmanager;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.dto.UserForm;
import com.example.taskmanager.domain.dto.UserDto;
import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.TaskPriority;
import com.example.taskmanager.domain.entity.TaskStatus;
import com.example.taskmanager.domain.entity.User;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class TestDataFactory {
    private TestDataFactory() { }

    public static final UUID USER_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");
    public static final UUID TASK_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");
    public static final Instant CREATED_AT = Instant.parse("2026-12-20T10:00:00Z");
    public static final Instant UPDATED_AT = Instant.parse("2026-12-20T11:00:00Z");

    public static User user() { return new User("person@example.com"); }

    public static TaskForm taskForm() {
        return new TaskForm("Prepare report", "Monthly summary", TaskPriority.HIGH, LocalDate.of(2026, 12, 31));
    }

    public static Task task(User owner) {
        return new Task("Prepare report", "Monthly summary", TaskPriority.HIGH, LocalDate.of(2026, 12, 31), owner);
    }

    public static TaskDto taskDto(UUID id, String title) {
        return new TaskDto(id, title, null, TaskStatus.TODO, TaskPriority.MEDIUM, null, CREATED_AT, UPDATED_AT);
    }

    public static TaskDto taskDto(UUID id, String title, String description, TaskPriority priority, LocalDate dueDate) {
        return new TaskDto(id, title, description, TaskStatus.TODO, priority, dueDate, CREATED_AT, UPDATED_AT);
    }

    public static UserForm userForm(String email) { return new UserForm(email); }

    public static UserDto userDto(UUID id, String email) { return new UserDto(id, email); }
}
