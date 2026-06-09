package com.lifeos.application.usecases;

import com.fasterxml.jackson.databind.JsonNode;
import com.lifeos.application.dto.GoalDto;
import com.lifeos.application.dto.GoalDto.GoalResponse;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.Goal;
import com.lifeos.domain.NotFoundException;
import java.time.Instant;
import java.util.UUID;

public class UpdateGoalUseCase {

    private final GoalRepository goalRepository;
    private final TaskRepository taskRepository;

    public UpdateGoalUseCase(GoalRepository goalRepository, TaskRepository taskRepository) {
        this.goalRepository = goalRepository;
        this.taskRepository = taskRepository;
    }

    public GoalResponse execute(UUID goalId, JsonNode patch) {
        Goal existing = goalRepository
                .findById(goalId)
                .orElseThrow(() -> new NotFoundException("Meta não encontrada"));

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

        Goal updated = new Goal(existing.id(), title, description, existing.createdAt(), Instant.now());
        Goal saved = goalRepository.save(updated);
        return GoalDto.toResponse(saved, (int) taskRepository.countByGoalId(saved.id()));
    }
}
