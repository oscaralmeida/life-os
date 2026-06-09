package com.lifeos.application.usecases;

import com.lifeos.domain.TaskFilter;
import java.time.LocalDate;

public record CompletedTaskQuery(TaskFilter.Criteria filters, String cursor, Integer limit) {

    public static final int DEFAULT_LIMIT = 50;
    public static final int MAX_LIMIT = 100;

    public static CompletedTaskQuery of(
            LocalDate dueBefore, LocalDate dueAfter, String cursor, Integer limit) {
        TaskFilter.Criteria criteria = null;
        if (dueBefore != null || dueAfter != null) {
            criteria = new TaskFilter.Criteria(null, dueBefore, dueAfter, null, null);
        }
        int effectiveLimit = limit == null ? DEFAULT_LIMIT : Math.min(Math.max(limit, 1), MAX_LIMIT);
        return new CompletedTaskQuery(criteria, cursor, effectiveLimit);
    }
}
