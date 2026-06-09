package com.lifeos.application.usecases;

import com.lifeos.application.dto.GoalDto;
import com.lifeos.application.dto.GoalDto.GoalListResponse;
import com.lifeos.application.dto.GoalDto.GoalResponse;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.Goal;
import java.util.Comparator;
import java.util.List;

public class ListGoalsUseCase {

    private final GoalRepository goalRepository;
    private final TaskRepository taskRepository;

    public ListGoalsUseCase(GoalRepository goalRepository, TaskRepository taskRepository) {
        this.goalRepository = goalRepository;
        this.taskRepository = taskRepository;
    }

    public GoalListResponse execute() {
        List<GoalResponse> items = goalRepository.findAll().stream()
                .sorted(Comparator.comparing(Goal::createdAt).thenComparing(Goal::id))
                .map(goal -> GoalDto.toResponse(goal, (int) taskRepository.countByGoalId(goal.id())))
                .toList();
        return new GoalListResponse(items);
    }
}
