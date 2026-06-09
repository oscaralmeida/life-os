package com.lifeos.application.usecases;

import com.lifeos.application.dto.GoalDto.GoalTaskListResponse;
import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskSortOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ListGoalTasksUseCase {

    private final GoalRepository goalRepository;
    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public ListGoalTasksUseCase(
            GoalRepository goalRepository, TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.goalRepository = goalRepository;
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public GoalTaskListResponse execute(UUID goalId) {
        if (!goalRepository.existsById(goalId)) {
            throw new NotFoundException("Meta não encontrada");
        }

        List<Task> tasks = new ArrayList<>(taskRepository.findTopLevelByGoalId(goalId));
        tasks.sort(TaskSortOrder.comparator());

        List<TaskResponse> items = taskEnricher.toResponses(tasks);
        return new GoalTaskListResponse(items);
    }
}
