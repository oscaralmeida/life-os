package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskListResponse;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.pagination.TaskCursor;
import com.lifeos.application.ports.TagRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskFilter;
import com.lifeos.domain.TaskSortOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class ListPendingTasksUseCase {

    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;
    private final TaskEnricher taskEnricher;

    public ListPendingTasksUseCase(
            TaskRepository taskRepository, TagRepository tagRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.tagRepository = tagRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskListResponse execute() {
        return execute(PendingTaskQuery.defaults());
    }

    public TaskListResponse execute(PendingTaskQuery query) {
        List<Task> pending = new ArrayList<>(taskRepository.findPendingTopLevel());

        TaskFilter.Criteria criteria = query.filters();
        if (criteria != null && hasActiveFilters(criteria)) {
            pending = pending.stream()
                    .filter(task -> {
                        Set<UUID> tagIds = tagRepository.findTagIdsByTaskId(task.id());
                        return TaskFilter.matches(task, criteria, tagIds);
                    })
                    .toList();
        }

        pending = new ArrayList<>(pending);
        pending.sort(TaskSortOrder.comparator());

        Optional<Task> cursorAnchor = TaskCursor.decodeAsAnchor(query.cursor());
        if (cursorAnchor.isPresent()) {
            Task anchor = cursorAnchor.get();
            pending = pending.stream()
                    .filter(task -> TaskCursor.isAfterCursor(task, anchor))
                    .toList();
        }

        int limit = query.limit() != null ? query.limit() : PendingTaskQuery.DEFAULT_LIMIT;
        boolean hasMore = pending.size() > limit;
        List<Task> page = hasMore ? pending.subList(0, limit) : pending;

        String nextCursor = null;
        if (hasMore && !page.isEmpty()) {
            nextCursor = TaskCursor.encode(page.get(page.size() - 1));
        }

        List<TaskResponse> items = taskEnricher.toResponses(page);
        return new TaskListResponse(items, nextCursor);
    }

    private static boolean hasActiveFilters(TaskFilter.Criteria criteria) {
        return (criteria.priorities() != null && !criteria.priorities().isEmpty())
                || criteria.dueBefore() != null
                || criteria.dueAfter() != null
                || (criteria.tagIds() != null && !criteria.tagIds().isEmpty())
                || criteria.goalId() != null;
    }
}
