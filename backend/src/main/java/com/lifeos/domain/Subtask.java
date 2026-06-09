package com.lifeos.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Subtask {

    private final UUID id;
    private final UUID parentTaskId;
    private final String title;
    private final TaskStatus status;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant completedAt;

    public Subtask(
            UUID id,
            UUID parentTaskId,
            String title,
            TaskStatus status,
            Instant createdAt,
            Instant updatedAt,
            Instant completedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.parentTaskId = Objects.requireNonNull(parentTaskId, "parentTaskId");
        this.title = Objects.requireNonNull(title, "title");
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
        this.completedAt = completedAt;
    }

    public UUID id() {
        return id;
    }

    public UUID parentTaskId() {
        return parentTaskId;
    }

    public String title() {
        return title;
    }

    public TaskStatus status() {
        return status;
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
