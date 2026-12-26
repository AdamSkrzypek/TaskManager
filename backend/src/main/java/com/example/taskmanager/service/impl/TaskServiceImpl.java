package com.example.taskmanager.service.impl;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.mappers.TaskMapper;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.service.TaskService;
import com.example.taskmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserService userService;

    @Override
    @Transactional
    public TaskDto createTask(TaskForm form, UUID userId) {
        User owner = userService.getUserById(userId);
        Task task = taskMapper.toEntity(form, owner);
        return taskMapper.toDto(taskRepository.saveAndFlush(task));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDto> getAllTasks(UUID userId) {
        return taskRepository.findAllByOwnerId(userId).stream()
                .map(taskMapper::toDto)
                .toList();
    }
}
