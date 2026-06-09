package com.lifeos.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskSortOrder;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TaskSortOrderTest {

    private static final Instant NOW = Instant.parse("2026-06-01T00:00:00Z");
    private static final Instant T1_CREATED = Instant.parse("2026-06-01T10:00:00Z");
    private static final Instant T2_CREATED = Instant.parse("2026-06-02T10:00:00Z");
    private static final Instant T3_CREATED = Instant.parse("2026-06-01T11:00:00Z");
    private static final Instant T4_CREATED = Instant.parse("2026-06-01T12:00:00Z");
    private static final Instant T5_CREATED = Instant.parse("2026-06-03T10:00:00Z");
    private static final Instant X_CREATED = Instant.parse("2026-06-01T08:00:00Z");
    private static final Instant YZ_CREATED = Instant.parse("2026-06-03T08:00:00Z");

    @Test
    void specExampleT1ThroughT5() {
        Task t1 = task(id("002"), Priority.HIGH, LocalDate.of(2026, 6, 10), T1_CREATED);
        Task t2 = task(id("001"), Priority.HIGH, LocalDate.of(2026, 6, 10), T2_CREATED);
        Task t3 = task(id("003"), Priority.HIGH, null, T3_CREATED);
        Task t4 = task(id("004"), Priority.HIGH, null, T4_CREATED);
        Task t5 = task(id("005"), Priority.MEDIUM, LocalDate.of(2026, 6, 5), T5_CREATED);

        List<Task> sorted = sort(List.of(t5, t3, t1, t4, t2));

        assertEquals(List.of(t1, t2, t3, t4, t5), sorted);
    }

    @Test
    void specExampleXThroughZ() {
        Task x = task(id("010"), Priority.HIGH, null, X_CREATED);
        Task y = task(id("008"), Priority.HIGH, null, YZ_CREATED);
        Task z = task(id("012"), Priority.HIGH, null, YZ_CREATED);

        List<Task> sorted = sort(List.of(z, y, x));

        assertEquals(List.of(x, y, z), sorted);
    }

    @Test
    void compareIsConsistentWithComparator() {
        Task a = task(id("100"), Priority.LOW, null, T1_CREATED);
        Task b = task(id("200"), Priority.HIGH, LocalDate.of(2026, 6, 1), T2_CREATED);
        assertTrue(TaskSortOrder.compare(a, b) > 0);
        assertTrue(TaskSortOrder.compare(b, a) < 0);
        assertEquals(0, TaskSortOrder.compare(a, a));
    }

    private static List<Task> sort(List<Task> tasks) {
        List<Task> copy = new ArrayList<>(tasks);
        copy.sort(TaskSortOrder::compare);
        return copy;
    }

    private static Task task(UUID id, Priority priority, LocalDate dueDate, Instant createdAt) {
        return new Task(
                id,
                "Tarefa " + id,
                null,
                priority,
                dueDate,
                TaskStatus.PENDING,
                null,
                createdAt,
                NOW,
                null);
    }

    private static UUID id(String suffix) {
        return UUID.fromString(
                "00000000-0000-4000-8000-" + String.format("%012d", Integer.parseInt(suffix)));
    }
}
