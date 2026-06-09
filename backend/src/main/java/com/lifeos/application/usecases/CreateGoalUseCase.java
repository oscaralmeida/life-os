package com.lifeos.application.usecases;

import com.lifeos.application.dto.GoalDto;
import com.lifeos.application.dto.GoalDto.GoalCreateRequest;
import com.lifeos.application.dto.GoalDto.GoalResponse;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.domain.Goal;
import java.time.Instant;
import java.util.UUID;

public class CreateGoalUseCase {

    private final GoalRepository goalRepository;

    public CreateGoalUseCase(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    public GoalResponse execute(GoalCreateRequest request) {
        String title = request.title() != null ? request.title().trim() : "";
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório");
        }

        Instant now = Instant.now();
        Goal goal = new Goal(UUID.randomUUID(), title, request.description(), now, now);
        Goal saved = goalRepository.save(goal);
        return GoalDto.toResponse(saved, 0);
    }
}
