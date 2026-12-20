package com.example.taskmanager.service.impl;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.User;
import com.example.taskmanager.mappers.TaskMapper;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.service.LocalUserProvider;
import com.example.taskmanager.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final LocalUserProvider localUserProvider;

    @Override
    @Transactional
    public TaskDto createTask(TaskForm form) {
        User owner = localUserProvider.getCurrentUser();
        Task task = taskMapper.toEntity(form, owner);
        return taskMapper.toDto(taskRepository.saveAndFlush(task));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDto> getAllTasks() {
        User owner = localUserProvider.getCurrentUser();

        return taskRepository.findAllByOwnerId(owner.getId()).stream()
                .map(taskMapper::toDto)
                .toList();
    }
}
