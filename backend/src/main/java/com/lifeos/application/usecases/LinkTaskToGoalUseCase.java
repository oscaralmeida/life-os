package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Task;
import java.time.Instant;
import java.util.UUID;

public class LinkTaskToGoalUseCase {

    private final TaskRepository taskRepository;
    private final GoalRepository goalRepository;
    private final TaskEnricher taskEnricher;

    public LinkTaskToGoalUseCase(
            TaskRepository taskRepository, GoalRepository goalRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.goalRepository = goalRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskResponse execute(UUID taskId, UUID goalId) {
        Task existing = taskRepository
                .findById(taskId)
                .orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        if (!goalRepository.existsById(goalId)) {
            throw new NotFoundException("Meta não encontrada");
        }

        Task linked = new Task(
                existing.id(),
                existing.title(),
                existing.description(),
                existing.priority(),
                existing.dueDate(),
                existing.status(),
                goalId,
                existing.createdAt(),
                Instant.now(),
                existing.completedAt());

        Task saved = taskRepository.save(linked);
        return taskEnricher.toResponse(saved);
    }
}
