package com.lifeos.application.usecases;

import com.lifeos.domain.Priority;
import com.lifeos.domain.TaskFilter;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PendingTaskQuery(TaskFilter.Criteria filters, String cursor, Integer limit) {

    public static final int DEFAULT_LIMIT = 50;
    public static final int MAX_LIMIT = 100;

    public static PendingTaskQuery of(
            List<Priority> priorities,
            LocalDate dueBefore,
            LocalDate dueAfter,
            List<UUID> tagIds,
            UUID goalId,
            String cursor,
            Integer limit) {
        TaskFilter.Criteria criteria = new TaskFilter.Criteria(priorities, dueBefore, dueAfter, tagIds, goalId);
        int effectiveLimit = limit == null ? DEFAULT_LIMIT : Math.min(Math.max(limit, 1), MAX_LIMIT);
        return new PendingTaskQuery(criteria, cursor, effectiveLimit);
    }

    public static PendingTaskQuery defaults() {
        return new PendingTaskQuery(null, null, DEFAULT_LIMIT);
    }
}
