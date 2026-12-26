package com.example.taskmanager.service;

import com.example.taskmanager.TestDataFactory;
import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.mappers.TaskMapper;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.service.exception.UserNotFoundException;
import com.example.taskmanager.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository taskRepository;

    @Mock
    TaskMapper taskMapper;

    @Mock
    UserService userService;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void createsTaskForUserId() {
        UUID userId = TestDataFactory.USER_ID;
        TaskForm form = TestDataFactory.taskForm();
        User owner = TestDataFactory.user();
        Task task = TestDataFactory.task(owner);
        TaskDto expected = TestDataFactory.taskDto(task.getId(), form.title());
        when(userService.getUserById(userId)).thenReturn(owner);
        when(taskMapper.toEntity(form, owner)).thenReturn(task);
        when(taskRepository.saveAndFlush(task)).thenReturn(task);
        when(taskMapper.toDto(task)).thenReturn(expected);

        assertSame(expected, taskService.createTask(form, userId));
        verify(userService).getUserById(userId);
        verify(taskMapper).toEntity(form, owner);
        verify(taskRepository).saveAndFlush(task);
    }

    @Test
    void failsToCreateWhenUserDoesNotExist() {
        TaskForm form = TestDataFactory.taskForm();
        UUID userId = TestDataFactory.USER_ID;
        when(userService.getUserById(userId)).thenThrow(new UserNotFoundException(userId));

        assertThrows(UserNotFoundException.class, () -> taskService.createTask(form, userId));
        verifyNoInteractions(taskMapper, taskRepository);
    }

    @Test
    void returnsTasksForUserId() {
        UUID userId = TestDataFactory.USER_ID;
        User owner = TestDataFactory.user();
        Task task = TestDataFactory.task(owner);
        TaskDto dto = TestDataFactory.taskDto(task.getId(), task.getTitle());
        when(taskRepository.findAllByOwnerId(userId)).thenReturn(List.of(task));
        when(taskMapper.toDto(task)).thenReturn(dto);

        assertEquals(List.of(dto), taskService.getAllTasks(userId));
        verifyNoInteractions(userService);
        verify(taskRepository).findAllByOwnerId(userId);
    }

    @Test
    void returnsEmptyListWhenUserHasNoTasks() {
        when(taskRepository.findAllByOwnerId(TestDataFactory.USER_ID)).thenReturn(List.of());

        assertTrue(taskService.getAllTasks(TestDataFactory.USER_ID).isEmpty());
        verify(taskRepository).findAllByOwnerId(TestDataFactory.USER_ID);
        verifyNoInteractions(userService);
        verifyNoInteractions(taskMapper);
    }
}
