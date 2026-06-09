package com.lifeos.application.usecases;

import com.fasterxml.jackson.databind.JsonNode;
import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.ApiPriority;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class UpdateTaskUseCase {

    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public UpdateTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskResponse execute(UUID taskId, JsonNode patch) {
        Task existing = taskRepository
                .findById(taskId)
                .orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        String title = existing.title();
        if (patch.has("title")) {
            title = patch.get("title").asText().trim();
            if (title.isEmpty()) {
                throw new IllegalArgumentException("Título é obrigatório");
            }
        }

        String description = existing.description();
        if (patch.has("description")) {
            description = patch.get("description").isNull() ? null : patch.get("description").asText();
        }

        Priority priority = existing.priority();
        if (patch.has("priority") && !patch.get("priority").isNull()) {
            priority = ApiPriority.fromJson(patch.get("priority").asText()).toDomain();
        }

        LocalDate dueDate = existing.dueDate();
        if (patch.has("due_date")) {
            dueDate = patch.get("due_date").isNull()
                    ? null
                    : LocalDate.parse(patch.get("due_date").asText());
        }

        Instant now = Instant.now();
        Task updated = new Task(
                existing.id(),
                title,
                description,
                priority,
                dueDate,
                existing.status(),
                existing.goalId(),
                existing.createdAt(),
                now,
                existing.completedAt());

        Task saved = taskRepository.save(updated);
        return taskEnricher.toResponse(saved);
    }
}
