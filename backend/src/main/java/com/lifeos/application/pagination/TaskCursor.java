package com.lifeos.application.pagination;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskSortOrder;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

/**
 * Cursor opaco para paginação estável da lista padrão (prioridade → vencimento → criação → id).
 */
public final class TaskCursor {

    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();

    private TaskCursor() {}

    public record CursorPayload(
            @JsonProperty("p") String priority,
            @JsonProperty("d") LocalDate dueDate,
            @JsonProperty("c") Instant createdAt,
            @JsonProperty("i") UUID id) {}

    public static String encode(Task task) {
        CursorPayload payload =
                new CursorPayload(task.priority().name(), task.dueDate(), task.createdAt(), task.id());
        try {
            byte[] json = MAPPER.writeValueAsBytes(payload);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(json);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to encode task cursor", e);
        }
    }

    public static Optional<Task> decodeAsAnchor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return Optional.empty();
        }
        try {
            byte[] json = Base64.getUrlDecoder().decode(cursor);
            CursorPayload payload = MAPPER.readValue(json, CursorPayload.class);
            Priority priority = Priority.valueOf(payload.priority());
            return Optional.of(new Task(
                    payload.id(),
                    "",
                    null,
                    priority,
                    payload.dueDate(),
                    com.lifeos.domain.TaskStatus.PENDING,
                    null,
                    payload.createdAt(),
                    payload.createdAt(),
                    null));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /** Tarefas que vêm depois do cursor na ordenação padrão. */
    public static boolean isAfterCursor(Task task, Task cursorAnchor) {
        return TaskSortOrder.compare(cursorAnchor, task) < 0;
    }
}
