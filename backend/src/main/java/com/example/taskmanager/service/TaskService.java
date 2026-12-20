package com.example.taskmanager.service;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;

import java.util.List;

public interface TaskService {

    TaskDto createTask(TaskForm form);
    List<TaskDto> getAllTasks();
}
