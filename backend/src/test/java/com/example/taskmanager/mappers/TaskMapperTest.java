package com.example.taskmanager.mappers;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.TaskPriority;
import com.example.taskmanager.domain.entity.TaskStatus;
import com.example.taskmanager.domain.entity.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class TaskMapperTest {

    private final TaskMapper taskMapper = Mappers.getMapper(TaskMapper.class);

    @Test
    void shouldMapFormAndOwnerToNewTask() {
        TaskForm form = new TaskForm("Prepare report", "Monthly summary", TaskPriority.HIGH, LocalDate.of(2026, 12, 31));
        User owner = new User("local@taskmanager.local");

        Task task = taskMapper.toEntity(form, owner);

        assertEquals(form.title(), task.getTitle());
        assertEquals(form.description(), task.getDescription());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertEquals(form.dueDate(), task.getDueDate());
        assertSame(owner, task.getOwner());
        assertEquals(List.of(task), owner.getTasks());
    }

    @Test
    void shouldDefaultPriorityToMediumWhenFormOmitsIt() {
        TaskForm form = new TaskForm("Call client", null, null, null);
        User owner = new User("local@taskmanager.local");

        Task task = taskMapper.toEntity(form, owner);

        assertEquals(TaskPriority.MEDIUM, task.getPriority());
        assertNull(task.getDescription());
        assertNull(task.getDueDate());
    }

    @Test
    void shouldMapTaskToDto() {
        User owner = new User("local@taskmanager.local");
        Task task = new Task("Prepare report", "Monthly summary", TaskPriority.HIGH, LocalDate.of(2026, 12, 31), owner);
        Instant createdAt = Instant.parse("2026-12-20T10:00:00Z");
        Instant updatedAt = Instant.parse("2026-12-20T11:00:00Z");
        ReflectionTestUtils.setField(task, "createdAt", createdAt);
        ReflectionTestUtils.setField(task, "updatedAt", updatedAt);
        task.changeStatus(TaskStatus.IN_PROGRESS);

        TaskDto dto = taskMapper.toDto(task);

        assertEquals(task.getId(), dto.id());
        assertEquals("Prepare report", dto.title());
        assertEquals("Monthly summary", dto.description());
        assertEquals(TaskStatus.IN_PROGRESS, dto.status());
        assertEquals(TaskPriority.HIGH, dto.priority());
        assertEquals(LocalDate.of(2026, 12, 31), dto.dueDate());
        assertEquals(createdAt, dto.createdAt());
        assertEquals(updatedAt, dto.updatedAt());
    }
}
