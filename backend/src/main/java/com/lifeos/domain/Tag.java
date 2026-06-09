package com.lifeos.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Tag {

    private final UUID id;
    private final String name;
    private final Instant createdAt;

    public Tag(UUID id, String name, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
