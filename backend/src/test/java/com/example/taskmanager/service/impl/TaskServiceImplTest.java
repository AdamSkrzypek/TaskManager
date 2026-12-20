package com.example.taskmanager.service.impl;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.TaskPriority;
import com.example.taskmanager.domain.entity.TaskStatus;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.mappers.TaskMapper;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.service.exception.LocalUserNotFoundException;
import com.example.taskmanager.service.LocalUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private LocalUserProvider localUserProvider;

    private TaskServiceImpl taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskServiceImpl(taskRepository, taskMapper, localUserProvider);
    }

    @Test
    void shouldCreateTaskForCurrentUser() {
        TaskForm form = new TaskForm("Prepare report", "Monthly summary", TaskPriority.HIGH, LocalDate.of(2026, 12, 31));
        User owner = new User("local@taskmanager.local");
        Task task = new Task(form.title(), form.description(), form.priority(), form.dueDate(), owner);
        Task saved = mock(Task.class);
        TaskDto expected = new TaskDto(
                UUID.randomUUID(),
                form.title(),
                form.description(),
                TaskStatus.TODO,
                form.priority(),
                form.dueDate(),
                Instant.now(),
                Instant.now()
        );

        when(localUserProvider.getCurrentUser()).thenReturn(owner);
        when(taskMapper.toEntity(form, owner)).thenReturn(task);
        when(taskRepository.saveAndFlush(task)).thenReturn(saved);
        when(taskMapper.toDto(saved)).thenReturn(expected);

        TaskDto result = taskService.createTask(form);

        assertSame(expected, result);
        verify(localUserProvider).getCurrentUser();
        verify(taskMapper).toEntity(form, owner);
        verify(taskRepository).saveAndFlush(task);
        verify(taskMapper).toDto(saved);
        verifyNoMoreInteractions(localUserProvider, taskMapper, taskRepository);
    }

    @Test
    void shouldFailTaskCreationWhenCurrentUserIsMissing() {
        TaskForm form = new TaskForm("Prepare report", null, null, null);
        UUID localUserId = UUID.randomUUID();
        when(localUserProvider.getCurrentUser()).thenThrow(new LocalUserNotFoundException(localUserId));

        LocalUserNotFoundException exception = assertThrows(
                LocalUserNotFoundException.class,
                () -> taskService.createTask(form)
        );

        assertTrue(exception.getMessage().contains(localUserId.toString()));
        verifyNoInteractions(taskMapper, taskRepository);
    }

    @Test
    void shouldReturnTasksOfCurrentUser() {
        User owner = new User("local@taskmanager.local");
        Task task = new Task("Prepare report", null, TaskPriority.LOW, null, owner);
        TaskDto expected = new TaskDto(
                task.getId(),
                task.getTitle(),
                null,
                TaskStatus.TODO,
                TaskPriority.LOW,
                null,
                null,
                null
        );

        when(localUserProvider.getCurrentUser()).thenReturn(owner);
        when(taskRepository.findAllByOwnerId(owner.getId())).thenReturn(List.of(task));
        when(taskMapper.toDto(task)).thenReturn(expected);

        List<TaskDto> result = taskService.getAllTasks();

        assertEquals(List.of(expected), result);
        verify(localUserProvider).getCurrentUser();
        verify(taskRepository).findAllByOwnerId(owner.getId());
        verify(taskMapper).toDto(task);
        verifyNoMoreInteractions(localUserProvider, taskMapper, taskRepository);
    }

    @Test
    void shouldReturnEmptyListWhenCurrentUserHasNoTasks() {
        User owner = new User("local@taskmanager.local");
        when(localUserProvider.getCurrentUser()).thenReturn(owner);
        when(taskRepository.findAllByOwnerId(owner.getId())).thenReturn(List.of());

        List<TaskDto> result = taskService.getAllTasks();

        assertTrue(result.isEmpty());
        verifyNoInteractions(taskMapper);
    }
}
