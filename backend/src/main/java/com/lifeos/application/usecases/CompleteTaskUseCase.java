package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;

public class CompleteTaskUseCase {

    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public CompleteTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskResponse execute(UUID taskId) {
        Task existing = taskRepository
                .findById(taskId)
                .orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        Instant now = Instant.now();
        Task completed = new Task(
                existing.id(),
                existing.title(),
                existing.description(),
                existing.priority(),
                existing.dueDate(),
                TaskStatus.COMPLETED,
                existing.goalId(),
                existing.createdAt(),
                now,
                now);

        Task saved = taskRepository.save(completed);
        return taskEnricher.toResponse(saved);
    }
}
