package com.example.taskmanager.service;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;

import java.util.List;
import java.util.UUID;

public interface TaskService {

    TaskDto createTask(TaskForm form, UUID userId);
    List<TaskDto> getAllTasks(UUID userId);
}
