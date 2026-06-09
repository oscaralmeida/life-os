package com.lifeos.application.usecases;

import com.fasterxml.jackson.databind.JsonNode;
import com.lifeos.application.dto.SubtaskDto;
import com.lifeos.application.dto.SubtaskDto.ApiSubtaskStatus;
import com.lifeos.application.dto.SubtaskDto.SubtaskResponse;
import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Subtask;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;

public class UpdateSubtaskUseCase {

    private final SubtaskRepository subtaskRepository;

    public UpdateSubtaskUseCase(SubtaskRepository subtaskRepository) {
        this.subtaskRepository = subtaskRepository;
    }

    public SubtaskResponse execute(UUID subtaskId, JsonNode body) {
        Subtask existing = subtaskRepository
                .findById(subtaskId)
                .orElseThrow(() -> new NotFoundException("Subtarefa não encontrada"));

        String title = existing.title();
        if (body.has("title") && !body.get("title").isNull()) {
            title = body.get("title").asText().trim();
            if (title.isEmpty()) {
                throw new IllegalArgumentException("Título é obrigatório");
            }
        }

        TaskStatus status = existing.status();
        if (body.has("status") && !body.get("status").isNull()) {
            status = TaskStatus.valueOf(
                    ApiSubtaskStatus.fromJson(body.get("status").asText()).name());
        }

        Instant completedAt = existing.completedAt();
        if (status == TaskStatus.COMPLETED && existing.status() != TaskStatus.COMPLETED) {
            completedAt = Instant.now();
        } else if (status == TaskStatus.PENDING) {
            completedAt = null;
        }

        Subtask updated = new Subtask(
                existing.id(),
                existing.parentTaskId(),
                title,
                status,
                existing.createdAt(),
                Instant.now(),
                completedAt);
        Subtask saved = subtaskRepository.save(updated);
        return SubtaskDto.toResponse(saved);
    }
}
