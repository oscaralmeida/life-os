package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskCreateRequest;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;

public class CreateTaskUseCase {

    private final TaskRepository taskRepository;
    private final GoalRepository goalRepository;
    private final TaskEnricher taskEnricher;

    public CreateTaskUseCase(
            TaskRepository taskRepository, GoalRepository goalRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.goalRepository = goalRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskResponse execute(TaskCreateRequest request) {
        String title = request.title() != null ? request.title().trim() : "";
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório");
        }

        if (request.goalId() != null && !goalRepository.existsById(request.goalId())) {
            throw new NotFoundException("Meta não encontrada");
        }

        Instant now = Instant.now();
        Task task = new Task(
                UUID.randomUUID(),
                title,
                request.description(),
                request.priority().toDomain(),
                request.dueDate(),
                TaskStatus.PENDING,
                request.goalId(),
                now,
                now,
                null);

        Task saved = taskRepository.save(task);
        return taskEnricher.toResponse(saved);
    }
}
