package com.lifeos.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifeos.domain.Goal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class GoalDto {

    private GoalDto() {}

    public record GoalCreateRequest(
            @NotBlank(message = "Título é obrigatório")
                    @Size(min = 1, max = 200, message = "Título deve ter entre 1 e 200 caracteres")
                    String title,
            String description) {}

    public record GoalUpdateRequest(
            @Size(min = 1, max = 200, message = "Título deve ter entre 1 e 200 caracteres") String title,
            String description) {}

    public record LinkTaskGoalRequest(@NotNull @JsonProperty("goal_id") UUID goalId) {}

    public record GoalResponse(
            UUID id,
            String title,
            String description,
            @JsonProperty("task_count") int taskCount,
            @JsonProperty("created_at") Instant createdAt,
            @JsonProperty("updated_at") Instant updatedAt) {}

    public record GoalDetailResponse(
            UUID id,
            String title,
            String description,
            @JsonProperty("task_count") int taskCount,
            List<TaskDto.TaskResponse> tasks,
            @JsonProperty("created_at") Instant createdAt,
            @JsonProperty("updated_at") Instant updatedAt) {}

    public record GoalListResponse(List<GoalResponse> items) {}

    public record GoalTaskListResponse(List<TaskDto.TaskResponse> items) {}

    public static GoalResponse toResponse(Goal goal, int taskCount) {
        return new GoalResponse(
                goal.id(),
                goal.title(),
                goal.description(),
                taskCount,
                goal.createdAt(),
                goal.updatedAt());
    }
}
