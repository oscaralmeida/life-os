package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;

public class UncompleteTaskUseCase {

    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public UncompleteTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskResponse execute(UUID taskId) {
        Task existing = taskRepository
                .findById(taskId)
                .orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        Instant now = Instant.now();
        Task reopened = new Task(
                existing.id(),
                existing.title(),
                existing.description(),
                existing.priority(),
                existing.dueDate(),
                TaskStatus.PENDING,
                existing.goalId(),
                existing.createdAt(),
                now,
                null);

        Task saved = taskRepository.save(reopened);
        return taskEnricher.toResponse(saved);
    }
}
