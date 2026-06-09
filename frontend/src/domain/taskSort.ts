import type { Priority, Task } from "./types";

const PRIORITY_WEIGHT: Record<Priority, number> = {
  high: 3,
  medium: 2,
  low: 1,
};

/**
 * Ordenação determinística (FR-003a): prioridade DESC → vencimento ASC (nulls last)
 * → criação ASC → id ASC.
 */
export function taskSort(left: Task, right: Task): number {
  const byPriority = PRIORITY_WEIGHT[right.priority] - PRIORITY_WEIGHT[left.priority];
  if (byPriority !== 0) {
    return byPriority;
  }

  const byDue = compareDueDate(left.due_date, right.due_date);
  if (byDue !== 0) {
    return byDue;
  }

  const byCreated = left.created_at.localeCompare(right.created_at);
  if (byCreated !== 0) {
    return byCreated;
  }

  return left.id.localeCompare(right.id);
}

export function sortTasks(tasks: Task[]): Task[] {
  return [...tasks].sort(taskSort);
}

function compareDueDate(left?: string | null, right?: string | null): number {
  const leftHasDue = left != null && left !== "";
  const rightHasDue = right != null && right !== "";
  if (leftHasDue && rightHasDue) {
    return left!.localeCompare(right!);
  }
  if (leftHasDue) {
    return -1;
  }
  if (rightHasDue) {
    return 1;
  }
  return 0;
}
