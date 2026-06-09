package com.lifeos.infrastructure.persistence;

import com.lifeos.domain.Subtask;
import com.lifeos.domain.TaskStatus;

final class SubtaskMapper {

    private SubtaskMapper() {}

    static Subtask toDomain(SubtaskEntity entity) {
        return new Subtask(
                entity.getId(),
                entity.getParentTaskId(),
                entity.getTitle(),
                TaskStatus.valueOf(entity.getStatus().toUpperCase()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCompletedAt());
    }

    static SubtaskEntity toEntity(Subtask subtask) {
        SubtaskEntity entity = new SubtaskEntity();
        entity.setId(subtask.id());
        entity.setParentTaskId(subtask.parentTaskId());
        entity.setTitle(subtask.title());
        entity.setStatus(subtask.status().name().toLowerCase());
        entity.setCreatedAt(subtask.createdAt());
        entity.setUpdatedAt(subtask.updatedAt());
        entity.setCompletedAt(subtask.completedAt());
        return entity;
    }
}
