package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskListResponse;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.application.usecases.CompletedTaskQuery;
import com.lifeos.application.usecases.ListCompletedTasksUseCase;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompletedTaskFilterTest {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskEnricher taskEnricher;

    private ListCompletedTasksUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListCompletedTasksUseCase(taskRepository, taskEnricher);
    }

    @Test
    void filtersCompletedTasksByDueDateRange() {
        UUID inRangeId = UUID.fromString("00000000-0000-4000-8000-000000000001");
        UUID outRangeId = UUID.fromString("00000000-0000-4000-8000-000000000002");
        UUID noDueId = UUID.fromString("00000000-0000-4000-8000-000000000003");

        Task inRange = task(inRangeId, LocalDate.of(2026, 6, 10));
        Task outRange = task(outRangeId, LocalDate.of(2026, 6, 20));
        Task noDue = task(noDueId, null);

        when(taskRepository.findCompletedTopLevel()).thenReturn(List.of(inRange, outRange, noDue));
        when(taskEnricher.toResponses(List.of(inRange))).thenReturn(List.of());

        CompletedTaskQuery query = CompletedTaskQuery.of(
                LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 5), null, 100);

        TaskListResponse response = useCase.execute(query);

        assertThat(response.items()).isEmpty();
    }

    private static Task task(UUID id, LocalDate dueDate) {
        return new Task(
                id,
                "Tarefa",
                null,
                Priority.MEDIUM,
                dueDate,
                TaskStatus.COMPLETED,
                null,
                NOW,
                NOW,
                NOW);
    }
}
