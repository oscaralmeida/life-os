package com.lifeos.domain;

/**
 * Prioridade da tarefa (alta > média > baixa na ordenação).
 */
public enum Priority {
    LOW(1),
    MEDIUM(2),
    HIGH(3);

    private final int sortWeight;

    Priority(int sortWeight) {
        this.sortWeight = sortWeight;
    }

    public int sortWeight() {
        return sortWeight;
    }
}
