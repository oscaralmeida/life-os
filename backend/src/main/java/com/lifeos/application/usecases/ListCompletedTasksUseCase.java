package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskListResponse;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.pagination.CompletedTaskCursor;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskFilter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ListCompletedTasksUseCase {

    private static final Comparator<Task> COMPLETED_ORDER = Comparator.comparing(
                    Task::completedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(Task::updatedAt, Comparator.reverseOrder())
            .thenComparing(Task::id);

    private final TaskRepository taskRepository;
    private final TaskEnricher taskEnricher;

    public ListCompletedTasksUseCase(TaskRepository taskRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskListResponse execute() {
        return execute(null, null);
    }

    public TaskListResponse execute(String cursor, Integer limit) {
        return execute(CompletedTaskQuery.of(null, null, cursor, limit));
    }

    public TaskListResponse execute(CompletedTaskQuery query) {
        List<Task> completed = new ArrayList<>(taskRepository.findCompletedTopLevel());

        TaskFilter.Criteria criteria = query.filters();
        if (criteria != null && hasDateFilters(criteria)) {
            completed = completed.stream()
                    .filter(task -> TaskFilter.matches(task, criteria, Set.of()))
                    .toList();
        }

        completed = new ArrayList<>(completed);
        completed.sort(COMPLETED_ORDER);

        Optional<Task> cursorAnchor = CompletedTaskCursor.decodeAsAnchor(query.cursor());
        if (cursorAnchor.isPresent()) {
            Task anchor = cursorAnchor.get();
            completed = completed.stream()
                    .filter(task -> CompletedTaskCursor.isAfterCursor(task, anchor))
                    .toList();
        }

        int effectiveLimit = query.limit() != null ? query.limit() : CompletedTaskQuery.DEFAULT_LIMIT;
        boolean hasMore = completed.size() > effectiveLimit;
        List<Task> page = hasMore ? completed.subList(0, effectiveLimit) : completed;

        String nextCursor = null;
        if (hasMore && !page.isEmpty()) {
            nextCursor = CompletedTaskCursor.encode(page.get(page.size() - 1));
        }

        List<TaskResponse> items = taskEnricher.toResponses(page);
        return new TaskListResponse(items, nextCursor);
    }

    private static boolean hasDateFilters(TaskFilter.Criteria criteria) {
        return criteria.dueBefore() != null || criteria.dueAfter() != null;
    }
}
