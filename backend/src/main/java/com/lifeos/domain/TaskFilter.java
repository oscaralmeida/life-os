package com.lifeos.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Regras de filtro para listagem de tarefas pendentes de topo (FR-011, data-model).
 */
public final class TaskFilter {

    private TaskFilter() {}

    public record Criteria(
            List<Priority> priorities,
            LocalDate dueBefore,
            LocalDate dueAfter,
            List<UUID> tagIds,
            UUID goalId) {}

    public static boolean matches(Task task, Criteria criteria, Set<UUID> taskTagIds) {
        if (criteria == null) {
            return true;
        }
        if (criteria.priorities() != null && !criteria.priorities().isEmpty()) {
            if (!criteria.priorities().contains(task.priority())) {
                return false;
            }
        }
        if (criteria.dueBefore() != null || criteria.dueAfter() != null) {
            if (task.dueDate() == null) {
                return false;
            }
            if (criteria.dueBefore() != null && task.dueDate().isAfter(criteria.dueBefore())) {
                return false;
            }
            if (criteria.dueAfter() != null && task.dueDate().isBefore(criteria.dueAfter())) {
                return false;
            }
        }
        if (criteria.tagIds() != null && !criteria.tagIds().isEmpty()) {
            if (!taskTagIds.containsAll(criteria.tagIds())) {
                return false;
            }
        }
        if (criteria.goalId() != null && !criteria.goalId().equals(task.goalId())) {
            return false;
        }
        return true;
    }
}
