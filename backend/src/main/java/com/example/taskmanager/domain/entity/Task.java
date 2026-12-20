package com.example.taskmanager.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "tasks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Task extends AbstractEntity {

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.TODO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TaskPriority priority = TaskPriority.MEDIUM;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;


    public Task(String title, String description, TaskPriority priority, LocalDate dueDate, User owner) {
        this.title = Objects.requireNonNull(title, "title cannot be null");
        this.description = description;
        this.priority = Objects.requireNonNull(priority, "priority cannot be null");
        this.dueDate = dueDate;
        assignTo(owner);
    }

    public void changeStatus(TaskStatus status) {
        this.status = Objects.requireNonNull(status, "status cannot be null");
    }

    public void changePriority(TaskPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority cannot be null");
    }

    void assignTo(User owner) {
        User newOwner = Objects.requireNonNull(owner, "owner cannot be null");
        if (this.owner == newOwner) {
            return;
        }

        if (this.owner != null) {
            this.owner.removeTask(this);
        }

        this.owner = newOwner;
        newOwner.addTask(this);
    }
}
