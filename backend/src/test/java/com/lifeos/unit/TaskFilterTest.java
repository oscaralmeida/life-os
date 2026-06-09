package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;

import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskFilter;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TaskFilterTest {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");

    private static Task task(Priority priority, LocalDate dueDate, UUID goalId) {
        return new Task(
                UUID.randomUUID(),
                "Tarefa",
                null,
                priority,
                dueDate,
                TaskStatus.PENDING,
                goalId,
                NOW,
                NOW,
                null);
    }

    @Test
    void filtersByPriority() {
        Task high = task(Priority.HIGH, null, null);
        Task low = task(Priority.LOW, null, null);
        var criteria = new TaskFilter.Criteria(List.of(Priority.HIGH), null, null, null, null);

        assertThat(TaskFilter.matches(high, criteria, Set.of())).isTrue();
        assertThat(TaskFilter.matches(low, criteria, Set.of())).isFalse();
    }

    @Test
    void filtersByDueDateRangeExcludingTasksWithoutDueDate() {
        Task withDue = task(Priority.MEDIUM, LocalDate.of(2026, 6, 10), null);
        Task noDue = task(Priority.MEDIUM, null, null);
        var criteria = new TaskFilter.Criteria(
                null, LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 5), null, null);

        assertThat(TaskFilter.matches(withDue, criteria, Set.of())).isTrue();
        assertThat(TaskFilter.matches(noDue, criteria, Set.of())).isFalse();
    }

    @Test
    void filtersByTagAndLogic() {
        UUID tagA = UUID.randomUUID();
        UUID tagB = UUID.randomUUID();
        Task task = task(Priority.LOW, null, null);
        var criteria = new TaskFilter.Criteria(null, null, null, List.of(tagA, tagB), null);

        assertThat(TaskFilter.matches(task, criteria, Set.of(tagA, tagB))).isTrue();
        assertThat(TaskFilter.matches(task, criteria, Set.of(tagA))).isFalse();
    }

    @Test
    void filtersByGoalId() {
        UUID goalId = UUID.randomUUID();
        Task linked = task(Priority.LOW, null, goalId);
        Task other = task(Priority.LOW, null, null);
        var criteria = new TaskFilter.Criteria(null, null, null, null, goalId);

        assertThat(TaskFilter.matches(linked, criteria, Set.of())).isTrue();
        assertThat(TaskFilter.matches(other, criteria, Set.of())).isFalse();
    }
}
