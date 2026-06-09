package com.lifeos.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifeos.domain.Subtask;
import com.lifeos.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SubtaskDto {

    private SubtaskDto() {}

    public record SubtaskCreateRequest(
            @NotBlank(message = "Título é obrigatório")
                    @Size(min = 1, max = 200, message = "Título deve ter entre 1 e 200 caracteres")
                    String title) {}

    public record SubtaskUpdateRequest(
            @Size(min = 1, max = 200, message = "Título deve ter entre 1 e 200 caracteres") String title,
            @JsonProperty("status") ApiSubtaskStatus status) {}

    public record SubtaskResponse(
            UUID id,
            @JsonProperty("parent_task_id") UUID parentTaskId,
            String title,
            @JsonProperty("status") ApiSubtaskStatus status,
            @JsonProperty("created_at") Instant createdAt,
            @JsonProperty("updated_at") Instant updatedAt,
            @JsonProperty("completed_at") Instant completedAt) {}

    public record SubtaskListResponse(List<SubtaskResponse> items) {}

    public enum ApiSubtaskStatus {
        PENDING("pending"),
        COMPLETED("completed");

        private final String json;

        ApiSubtaskStatus(String json) {
            this.json = json;
        }

        @com.fasterxml.jackson.annotation.JsonValue
        public String toJson() {
            return json;
        }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ApiSubtaskStatus fromJson(String value) {
            if (value == null) {
                return null;
            }
            for (ApiSubtaskStatus s : values()) {
                if (s.json.equalsIgnoreCase(value)) {
                    return s;
                }
            }
            throw new IllegalArgumentException("Status inválido: " + value);
        }

        public static ApiSubtaskStatus fromDomain(TaskStatus status) {
            return valueOf(status.name());
        }
    }

    public static SubtaskResponse toResponse(Subtask subtask) {
        return new SubtaskResponse(
                subtask.id(),
                subtask.parentTaskId(),
                subtask.title(),
                ApiSubtaskStatus.fromDomain(subtask.status()),
                subtask.createdAt(),
                subtask.updatedAt(),
                subtask.completedAt());
    }
}
