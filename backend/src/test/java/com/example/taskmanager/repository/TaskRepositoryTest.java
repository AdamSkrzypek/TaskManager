package com.example.taskmanager.repository;

import com.example.taskmanager.domain.entity.Task;
import com.example.taskmanager.domain.entity.TaskPriority;
import com.example.taskmanager.domain.entity.TaskStatus;
import com.example.taskmanager.domain.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldReturnOnlyTasksOwnedByGivenUser() {
        User owner = userRepository.save(new User(uniqueEmail("owner")));
        User otherOwner = userRepository.save(new User(uniqueEmail("other")));

        Task ownerTask = taskRepository.save(new Task("Owner task", null, TaskPriority.LOW, null, owner));
        taskRepository.save(new Task("Other task", null, TaskPriority.HIGH, null, otherOwner));
        entityManager.flush();
        entityManager.clear();

        List<Task> result = taskRepository.findAllByOwnerId(owner.getId());
        Task task = result.getFirst();

        assertEquals(1, result.size());
        assertEquals(ownerTask.getId(), task.getId());
        assertEquals("Owner task", task.getTitle());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertEquals(TaskPriority.LOW, task.getPriority());
    }

    private static String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@taskmanager.local";
    }
}
