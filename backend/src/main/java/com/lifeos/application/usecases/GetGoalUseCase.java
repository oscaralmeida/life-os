package com.lifeos.application.usecases;

import com.lifeos.application.dto.GoalDto;
import com.lifeos.application.dto.GoalDto.GoalDetailResponse;
import com.lifeos.application.TaskEnricher;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskSortOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GetGoalUseCase {

    private final GoalRepository goalRepository;
    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public GetGoalUseCase(
            GoalRepository goalRepository, TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.goalRepository = goalRepository;
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public GoalDetailResponse execute(UUID goalId) {
        var goal = goalRepository
                .findById(goalId)
                .orElseThrow(() -> new NotFoundException("Meta não encontrada"));

        List<Task> tasks = new ArrayList<>(taskRepository.findTopLevelByGoalId(goalId));
        tasks.sort(TaskSortOrder.comparator());

        List<com.lifeos.application.dto.TaskDto.TaskResponse> taskResponses = taskEnricher.toResponses(tasks);

        return new GoalDetailResponse(
                goal.id(),
                goal.title(),
                goal.description(),
                taskResponses.size(),
                taskResponses,
                goal.createdAt(),
                goal.updatedAt());
    }
}
