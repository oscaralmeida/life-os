package com.lifeos.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Goal {

    private final UUID id;
    private final String title;
    private final String description;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Goal(UUID id, String title, String description, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.description = description;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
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

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
