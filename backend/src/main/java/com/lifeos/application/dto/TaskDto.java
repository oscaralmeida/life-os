package com.lifeos.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifeos.application.dto.SubtaskDto.SubtaskResponse;
import com.lifeos.application.dto.TagDto.TagResponse;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Subtask;
import com.lifeos.domain.Tag;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class TaskDto {

    private TaskDto() {}

    public record TaskUpdateRequest(
            @Size(min = 1, max = 200, message = "Título deve ter entre 1 e 200 caracteres")
                    String title,
            String description,
            @JsonProperty("priority") ApiPriority priority,
            @JsonProperty("due_date") LocalDate dueDate) {}

    public record TaskCreateRequest(
            @NotBlank(message = "Título é obrigatório")
                    @Size(min = 1, max = 200, message = "Título deve ter entre 1 e 200 caracteres")
                    String title,
            String description,
            @NotNull(message = "Prioridade é obrigatória") @JsonProperty("priority") ApiPriority priority,
            @JsonProperty("due_date") LocalDate dueDate,
            @JsonProperty("goal_id") UUID goalId) {}

    public record TaskResponse(
            UUID id,
            String title,
            String description,
            @JsonProperty("priority") ApiPriority priority,
            @JsonProperty("due_date") LocalDate dueDate,
            @JsonProperty("status") ApiTaskStatus status,
            @JsonProperty("goal_id") UUID goalId,
            List<TagResponse> tags,
            @JsonProperty("subtask_summary") SubtaskSummaryResponse subtaskSummary,
            @JsonProperty("created_at") Instant createdAt,
            @JsonProperty("updated_at") Instant updatedAt,
            @JsonProperty("completed_at") Instant completedAt) {}

    public record SubtaskSummaryResponse(int total, int completed) {}

    public record TaskDetailResponse(
            UUID id,
            String title,
            String description,
            @JsonProperty("priority") ApiPriority priority,
            @JsonProperty("due_date") LocalDate dueDate,
            @JsonProperty("status") ApiTaskStatus status,
            @JsonProperty("goal_id") UUID goalId,
            List<TagResponse> tags,
            @JsonProperty("subtask_summary") SubtaskSummaryResponse subtaskSummary,
            List<SubtaskResponse> subtasks,
            @JsonProperty("created_at") Instant createdAt,
            @JsonProperty("updated_at") Instant updatedAt,
            @JsonProperty("completed_at") Instant completedAt) {}

    public record TaskListResponse(List<TaskResponse> items, @JsonProperty("next_cursor") String nextCursor) {}

    public enum ApiPriority {
        LOW("low"),
        MEDIUM("medium"),
        HIGH("high");

        private final String json;

        ApiPriority(String json) {
            this.json = json;
        }

        @com.fasterxml.jackson.annotation.JsonValue
        public String toJson() {
            return json;
        }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ApiPriority fromJson(String value) {
            if (value == null) {
                return null;
            }
            for (ApiPriority p : values()) {
                if (p.json.equalsIgnoreCase(value)) {
                    return p;
                }
            }
            throw new IllegalArgumentException("Prioridade inválida: " + value);
        }

        public Priority toDomain() {
            return Priority.valueOf(name());
        }

        public static ApiPriority fromDomain(Priority priority) {
            return valueOf(priority.name());
        }
    }

    public enum ApiTaskStatus {
        PENDING("pending"),
        COMPLETED("completed");

        private final String json;

        ApiTaskStatus(String json) {
            this.json = json;
        }

        @com.fasterxml.jackson.annotation.JsonValue
        public String toJson() {
            return json;
        }

        public static ApiTaskStatus fromDomain(TaskStatus status) {
            return valueOf(status.name());
        }
    }

    public static TaskResponse toResponse(Task task, List<Tag> tags, SubtaskSummaryResponse subtaskSummary) {
        List<TagResponse> tagResponses = tags.stream().map(TagDto::toResponse).toList();
        return new TaskResponse(
                task.id(),
                task.title(),
                task.description(),
                ApiPriority.fromDomain(task.priority()),
                task.dueDate(),
                ApiTaskStatus.fromDomain(task.status()),
                task.goalId(),
                tagResponses,
                subtaskSummary,
                task.createdAt(),
                task.updatedAt(),
                task.completedAt());
    }

    public static TaskDetailResponse toDetailResponse(
            Task task, List<Tag> tags, SubtaskSummaryResponse subtaskSummary, List<Subtask> subtasks) {
        List<TagResponse> tagResponses = tags.stream().map(TagDto::toResponse).toList();
        List<SubtaskResponse> subtaskResponses = subtasks.stream().map(SubtaskDto::toResponse).toList();
        return new TaskDetailResponse(
                task.id(),
                task.title(),
                task.description(),
                ApiPriority.fromDomain(task.priority()),
                task.dueDate(),
                ApiTaskStatus.fromDomain(task.status()),
                task.goalId(),
                tagResponses,
                subtaskSummary,
                subtaskResponses,
                task.createdAt(),
                task.updatedAt(),
                task.completedAt());
    }
}
