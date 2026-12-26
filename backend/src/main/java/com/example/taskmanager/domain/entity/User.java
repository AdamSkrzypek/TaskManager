package com.example.taskmanager.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Locale;

@Entity
@Table(name = "users", uniqueConstraints =
        @UniqueConstraint(name = "uq_users_email", columnNames = "email"))
@NoArgsConstructor
public class User extends AbstractEntity {

    @Getter
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @OneToMany(mappedBy = "owner")
    @Getter(AccessLevel.NONE)
    private List<Task> tasks = new ArrayList<>();

    public User(String email) {
        this.email = Objects.requireNonNull(email, "email cannot be null").trim().toLowerCase(Locale.ROOT);
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public void assignTask(Task task) {
        Objects.requireNonNull(task, "task cannot be null");
        task.assignTo(this);
    }

    void addTask(Task task) {
        if (!tasks.contains(task)) {
            tasks.add(task);
        }
    }

    void removeTask(Task task) {
        tasks.remove(task);
    }
}
