package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskDetailResponse;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import java.util.UUID;

public class GetTaskUseCase {

    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public GetTaskUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskDetailResponse execute(UUID taskId) {
        return taskRepository
                .findById(taskId)
                .map(taskEnricher::toDetailResponse)
                .orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));
    }
}
