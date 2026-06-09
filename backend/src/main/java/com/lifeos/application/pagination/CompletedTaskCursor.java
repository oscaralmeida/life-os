package com.lifeos.application.pagination;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifeos.domain.Task;
import java.time.Instant;
import java.util.Base64;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

/** Cursor para paginação de tarefas concluídas (completed_at DESC → updated_at DESC → id). */
public final class CompletedTaskCursor {

    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();

    private static final Comparator<Task> ORDER = Comparator.comparing(
                    Task::completedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(Task::updatedAt, Comparator.reverseOrder())
            .thenComparing(Task::id);

    private CompletedTaskCursor() {}

    public record CursorPayload(
            @JsonProperty("x") Instant completedAt,
            @JsonProperty("u") Instant updatedAt,
            @JsonProperty("i") UUID id) {}

    public static String encode(Task task) {
        CursorPayload payload = new CursorPayload(task.completedAt(), task.updatedAt(), task.id());
        try {
            byte[] json = MAPPER.writeValueAsBytes(payload);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(json);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to encode completed task cursor", e);
        }
    }

    public static Optional<Task> decodeAsAnchor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return Optional.empty();
        }
        try {
            byte[] json = Base64.getUrlDecoder().decode(cursor);
            CursorPayload payload = MAPPER.readValue(json, CursorPayload.class);
            return Optional.of(new Task(
                    payload.id(),
                    "",
                    null,
                    com.lifeos.domain.Priority.MEDIUM,
                    null,
                    com.lifeos.domain.TaskStatus.COMPLETED,
                    null,
                    payload.updatedAt(),
                    payload.updatedAt(),
                    payload.completedAt()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public static boolean isAfterCursor(Task task, Task cursorAnchor) {
        return ORDER.compare(cursorAnchor, task) < 0;
    }
}
