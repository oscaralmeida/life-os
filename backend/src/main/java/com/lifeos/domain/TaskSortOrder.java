package com.lifeos.domain;

import java.util.Comparator;

/**
 * Ordenação determinística da lista padrão (FR-003, FR-003a):
 * prioridade DESC → vencimento ASC (nulls last) → criação ASC → id ASC.
 */
public final class TaskSortOrder {

    private static final Comparator<Task> COMPARATOR = Comparator
            .comparing(Task::priority, Comparator.comparingInt(Priority::sortWeight).reversed())
            .thenComparing(Task::dueDate, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Task::createdAt)
            .thenComparing(Task::id);

    private TaskSortOrder() {
    }

    public static int compare(Task left, Task right) {
        return COMPARATOR.compare(left, right);
    }

    public static Comparator<Task> comparator() {
        return COMPARATOR;
    }
}
