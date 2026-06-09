package com.lifeos.infrastructure.persistence;

import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;

final class TaskMapper {

    private TaskMapper() {
    }

    static Task toDomain(TaskEntity entity) {
        return new Task(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                Priority.valueOf(entity.getPriority().toUpperCase()),
                entity.getDueDate(),
                TaskStatus.valueOf(entity.getStatus().toUpperCase()),
                entity.getGoalId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCompletedAt());
    }

    static TaskEntity toEntity(Task task) {
        TaskEntity entity = new TaskEntity();
        entity.setId(task.id());
        entity.setTitle(task.title());
        entity.setDescription(task.description());
        entity.setPriority(task.priority().name().toLowerCase());
        entity.setDueDate(task.dueDate());
        entity.setStatus(task.status().name().toLowerCase());
        entity.setGoalId(task.goalId());
        entity.setParentTaskId(null);
        entity.setCreatedAt(task.createdAt());
        entity.setUpdatedAt(task.updatedAt());
        entity.setCompletedAt(task.completedAt());
        return entity;
    }
}
