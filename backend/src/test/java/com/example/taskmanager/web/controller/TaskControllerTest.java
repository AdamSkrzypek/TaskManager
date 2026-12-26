package com.example.taskmanager.web.controller;

import com.example.taskmanager.TestDataFactory;
import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.TaskPriority;
import com.example.taskmanager.service.TaskService;
import com.example.taskmanager.service.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {
    @Autowired MockMvc mockMvc;
    @MockitoBean TaskService taskService;

    @Test
    void createsTask() throws Exception {
        TaskDto response = TestDataFactory.taskDto(TestDataFactory.TASK_ID, "Prepare report",
                "Monthly summary", TaskPriority.HIGH, LocalDate.of(2026, 12, 31));
        when(taskService.createTask(any(TaskForm.class), any(UUID.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/tasks").header("X-User-Id", TestDataFactory.USER_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Prepare report\",\"description\":\"Monthly summary\",\"priority\":\"HIGH\",\"dueDate\":\"2026-12-31\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TestDataFactory.TASK_ID.toString()))
                .andExpect(jsonPath("$.title").value("Prepare report"))
                .andExpect(jsonPath("$.description").value("Monthly summary"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-31"));

        ArgumentCaptor<TaskForm> form = ArgumentCaptor.forClass(TaskForm.class);
        verify(taskService).createTask(form.capture(), org.mockito.ArgumentMatchers.eq(TestDataFactory.USER_ID));
        assertEquals(TestDataFactory.taskForm(), form.getValue());
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        assertInvalidTask("{\"title\":\"   \"}", "title", "title must not be blank");
    }

    @Test
    void rejectsTitleThatIsTooShort() throws Exception {
        assertInvalidTask("{\"title\":\"ab\"}", "title",
                "title must contain at least 3 chars and not more than 120");
    }

    @Test
    void rejectsDescriptionThatIsTooLong() throws Exception {
        assertInvalidTask("{\"title\":\"Valid title\",\"description\":\"" + "x".repeat(2001) + "\"}",
                "description", "description must contain max 2000 chars");
    }

    @Test
    void rejectsUnknownPriority() throws Exception {
        mockMvc.perform(post("/api/v1/tasks").header("X-User-Id", TestDataFactory.USER_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Valid title\",\"priority\":\"URGENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or unreadable request body"));
        verifyNoInteractions(taskService);
    }

    @Test
    void returnsTasksFromService() throws Exception {
        TaskDto first = TestDataFactory.taskDto(UUID.randomUUID(), "First task");
        TaskDto second = TestDataFactory.taskDto(UUID.randomUUID(), "Second task");
        when(taskService.getAllTasks(TestDataFactory.USER_ID)).thenReturn(List.of(first, second));

        mockMvc.perform(get("/api/v1/tasks").header("X-User-Id", TestDataFactory.USER_ID.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(first.id().toString()))
                .andExpect(jsonPath("$[1].id").value(second.id().toString()));
        verify(taskService).getAllTasks(TestDataFactory.USER_ID);
    }

    @Test
    void returnsServerErrorWhenUserIsMissing() throws Exception {
        when(taskService.getAllTasks(TestDataFactory.USER_ID))
                .thenThrow(new UserNotFoundException(TestDataFactory.USER_ID));

        mockMvc.perform(get("/api/v1/tasks").header("X-User-Id", TestDataFactory.USER_ID.toString()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message", containsString(TestDataFactory.USER_ID.toString())));
    }

    private void assertInvalidTask(String body, String field, String message) throws Exception {
        mockMvc.perform(post("/api/v1/tasks").header("X-User-Id", TestDataFactory.USER_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value(field))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(message));
        verifyNoInteractions(taskService);
    }
}
