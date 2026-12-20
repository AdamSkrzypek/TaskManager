package com.example.taskmanager.mappers;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(target = "title", source = "form.title")
    @Mapping(target = "description", source = "form.description")
    @Mapping(target = "priority", source = "form.priority", defaultValue = "MEDIUM")
    @Mapping(target = "dueDate", source = "form.dueDate")
    @Mapping(target = "owner", source = "owner")
    Task toEntity(TaskForm form, User owner);

    TaskDto toDto(Task task);
}
