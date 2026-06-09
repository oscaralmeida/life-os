package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Task;
import java.time.Instant;
import java.util.UUID;

public class UnlinkTaskFromGoalUseCase {

    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public UnlinkTaskFromGoalUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskResponse execute(UUID taskId) {
        Task existing = taskRepository
                .findById(taskId)
                .orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        Task unlinked = new Task(
                existing.id(),
                existing.title(),
                existing.description(),
                existing.priority(),
                existing.dueDate(),
                existing.status(),
                null,
                existing.createdAt(),
                Instant.now(),
                existing.completedAt());

        Task saved = taskRepository.save(unlinked);
        return taskEnricher.toResponse(saved);
    }
}
