package com.example.taskmanager.web.controller;

import com.example.taskmanager.domain.dto.TaskDto;
import com.example.taskmanager.domain.dto.TaskForm;
import com.example.taskmanager.domain.entity.TaskPriority;
import com.example.taskmanager.domain.entity.TaskStatus;
import com.example.taskmanager.service.TaskService;
import com.example.taskmanager.service.exception.LocalUserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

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

    private static final UUID TASK_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");
    private static final Instant CREATED_AT = Instant.parse("2026-12-20T10:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-12-20T11:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void shouldCreateTaskAndReturnRepresentation() throws Exception {
        TaskDto response = new TaskDto(
                TASK_ID,
                "Prepare report",
                "Monthly summary",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 31),
                CREATED_AT,
                UPDATED_AT
        );
        when(taskService.createTask(any(TaskForm.class))).thenReturn(response);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Prepare report",
                                  "description": "Monthly summary",
                                  "priority": "HIGH",
                                  "dueDate": "2026-12-31"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TASK_ID.toString()))
                .andExpect(jsonPath("$.title").value("Prepare report"))
                .andExpect(jsonPath("$.description").value("Monthly summary"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-31"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-20T10:00:00Z"))
                .andExpect(jsonPath("$.updatedAt").value("2026-12-20T11:00:00Z"))
                .andExpect(jsonPath("$.userId").doesNotExist())
                .andExpect(jsonPath("$.owner").doesNotExist())
                .andExpect(jsonPath("$.version").doesNotExist());

        ArgumentCaptor<TaskForm> formCaptor = ArgumentCaptor.forClass(TaskForm.class);
        verify(taskService).createTask(formCaptor.capture());
        assertEquals(
                new TaskForm("Prepare report", "Monthly summary", TaskPriority.HIGH, LocalDate.of(2026, 12, 31)),
                formCaptor.getValue()
        );
    }

    @Test
    void shouldBindRequestWithOnlyTitle() throws Exception {
        when(taskService.createTask(any(TaskForm.class))).thenReturn(taskDto("Call client"));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Call client"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Call client"));

        ArgumentCaptor<TaskForm> formCaptor = ArgumentCaptor.forClass(TaskForm.class);
        verify(taskService).createTask(formCaptor.capture());
        assertEquals(new TaskForm("Call client", null, null, null), formCaptor.getValue());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void shouldRejectInvalidRequest(String scenario, String requestBody, String field, String message) throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors", hasSize(1)))
                .andExpect(jsonPath("$.fieldErrors[0].field").value(field))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(message));

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldRejectUnknownPriority() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Valid title", "priority": "URGENT"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed or unreadable request body"))
                .andExpect(jsonPath("$.fieldErrors").isEmpty());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldReturnTasksFromService() throws Exception {
        TaskDto first = taskDto("First task");
        TaskDto second = taskDto("Second task");
        when(taskService.getAllTasks()).thenReturn(List.of(first, second));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(first.id().toString()))
                .andExpect(jsonPath("$[0].title").value("First task"))
                .andExpect(jsonPath("$[1].id").value(second.id().toString()))
                .andExpect(jsonPath("$[1].title").value("Second task"));

        verify(taskService).getAllTasks();
    }

    @Test
    void shouldReturnServerErrorWhenLocalUserIsMissing() throws Exception {
        UUID localUserId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        when(taskService.getAllTasks()).thenThrow(new LocalUserNotFoundException(localUserId));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message", containsString("Local user " + localUserId)));
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of(
                        "missing title",
                        """
                        {"description": "No title"}
                        """,
                        "title",
                        "title must not be blank"
                ),
                Arguments.of(
                        "blank title",
                        """
                        {"title": "   "}
                        """,
                        "title",
                        "title must not be blank"
                ),
                Arguments.of(
                        "too short title",
                        """
                        {"title": "ab"}
                        """,
                        "title",
                        "title must contain at least 3 chars and not more than 120"
                ),
                Arguments.of(
                        "too long description",
                        """
                        {"title": "Valid title", "description": "%s"}
                        """.formatted("x".repeat(2001)),
                        "description",
                        "description must contain max 2000 chars"
                )
        );
    }

    private static TaskDto taskDto(String title) {
        return new TaskDto(
                UUID.randomUUID(),
                title,
                null,
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null,
                CREATED_AT,
                UPDATED_AT
        );
    }
}
