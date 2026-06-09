package com.lifeos.application.usecases;

import com.lifeos.application.ports.GoalRepository;
import com.lifeos.domain.NotFoundException;
import java.util.UUID;

public class DeleteGoalUseCase {

    private final GoalRepository goalRepository;

    public DeleteGoalUseCase(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    public void execute(UUID goalId) {
        if (!goalRepository.existsById(goalId)) {
            throw new NotFoundException("Meta não encontrada");
        }
        goalRepository.deleteById(goalId);
    }
}
