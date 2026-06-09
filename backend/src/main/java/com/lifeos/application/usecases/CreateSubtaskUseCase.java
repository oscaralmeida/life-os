package com.lifeos.application.usecases;

import com.lifeos.application.dto.SubtaskDto;
import com.lifeos.application.dto.SubtaskDto.SubtaskCreateRequest;
import com.lifeos.application.dto.SubtaskDto.SubtaskResponse;
import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Subtask;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;

public class CreateSubtaskUseCase {

    private final TaskRepository taskRepository;
    private final SubtaskRepository subtaskRepository;

    public CreateSubtaskUseCase(TaskRepository taskRepository, SubtaskRepository subtaskRepository) {
        this.taskRepository = taskRepository;
        this.subtaskRepository = subtaskRepository;
    }

    public SubtaskResponse execute(UUID parentTaskId, SubtaskCreateRequest request) {
        taskRepository.findById(parentTaskId).orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        String title = request.title() != null ? request.title().trim() : "";
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório");
        }

        Instant now = Instant.now();
        Subtask subtask =
                new Subtask(UUID.randomUUID(), parentTaskId, title, TaskStatus.PENDING, now, now, null);
        Subtask saved = subtaskRepository.save(subtask);
        return SubtaskDto.toResponse(saved);
    }
}
