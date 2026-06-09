package com.lifeos.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Tarefa de topo (parent_task_id nulo na persistência).
 */
public final class Task {

    private final UUID id;
    private final String title;
    private final String description;
    private final Priority priority;
    private final LocalDate dueDate;
    private final TaskStatus status;
    private final UUID goalId;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant completedAt;

    public Task(
            UUID id,
            String title,
            String description,
            Priority priority,
            LocalDate dueDate,
            TaskStatus status,
            UUID goalId,
            Instant createdAt,
            Instant updatedAt,
            Instant completedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.description = description;
        this.priority = Objects.requireNonNull(priority, "priority");
        this.dueDate = dueDate;
        this.status = Objects.requireNonNull(status, "status");
        this.goalId = goalId;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
        this.completedAt = completedAt;
    }

    public UUID id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public Priority priority() {
        return priority;
    }

    public LocalDate dueDate() {
        return dueDate;
    }

    public TaskStatus status() {
        return status;
    }

    public UUID goalId() {
        return goalId;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Instant completedAt() {
        return completedAt;
    }
}
