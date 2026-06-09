package com.lifeos.infrastructure.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.lifeos.application.dto.GoalDto.GoalCreateRequest;
import com.lifeos.application.dto.GoalDto.GoalDetailResponse;
import com.lifeos.application.dto.GoalDto.GoalListResponse;
import com.lifeos.application.dto.GoalDto.GoalResponse;
import com.lifeos.application.dto.GoalDto.GoalTaskListResponse;
import com.lifeos.application.usecases.CreateGoalUseCase;
import com.lifeos.application.usecases.DeleteGoalUseCase;
import com.lifeos.application.usecases.GetGoalUseCase;
import com.lifeos.application.usecases.ListGoalTasksUseCase;
import com.lifeos.application.usecases.ListGoalsUseCase;
import com.lifeos.application.usecases.UpdateGoalUseCase;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/goals")
public class GoalController {

    private final CreateGoalUseCase createGoalUseCase;
    private final ListGoalsUseCase listGoalsUseCase;
    private final GetGoalUseCase getGoalUseCase;
    private final UpdateGoalUseCase updateGoalUseCase;
    private final DeleteGoalUseCase deleteGoalUseCase;
    private final ListGoalTasksUseCase listGoalTasksUseCase;

    public GoalController(
            CreateGoalUseCase createGoalUseCase,
            ListGoalsUseCase listGoalsUseCase,
            GetGoalUseCase getGoalUseCase,
            UpdateGoalUseCase updateGoalUseCase,
            DeleteGoalUseCase deleteGoalUseCase,
            ListGoalTasksUseCase listGoalTasksUseCase) {
        this.createGoalUseCase = createGoalUseCase;
        this.listGoalsUseCase = listGoalsUseCase;
        this.getGoalUseCase = getGoalUseCase;
        this.updateGoalUseCase = updateGoalUseCase;
        this.deleteGoalUseCase = deleteGoalUseCase;
        this.listGoalTasksUseCase = listGoalTasksUseCase;
    }

    @GetMapping
    GoalListResponse listGoals() {
        return listGoalsUseCase.execute();
    }

    @PostMapping
    ResponseEntity<GoalResponse> createGoal(@Valid @RequestBody GoalCreateRequest request) {
        GoalResponse created = createGoalUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{goalId}")
    GoalDetailResponse getGoal(@PathVariable UUID goalId) {
        return getGoalUseCase.execute(goalId);
    }

    @PatchMapping("/{goalId}")
    GoalResponse updateGoal(@PathVariable UUID goalId, @RequestBody JsonNode body) {
        return updateGoalUseCase.execute(goalId, body);
    }

    @DeleteMapping("/{goalId}")
    ResponseEntity<Void> deleteGoal(@PathVariable UUID goalId) {
        deleteGoalUseCase.execute(goalId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{goalId}/tasks")
    GoalTaskListResponse listGoalTasks(@PathVariable UUID goalId) {
        return listGoalTasksUseCase.execute(goalId);
    }
}
