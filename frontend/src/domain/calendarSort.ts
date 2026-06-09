import type { Priority, Task } from "./types";

const PRIORITY_WEIGHT: Record<Priority, number> = {
  high: 3,
  medium: 2,
  low: 1,
};

/** Ordenação intradiária: prioridade DESC → criação ASC → id ASC */
export function calendarSortTasks(tasks: Task[]): Task[] {
  return [...tasks].sort((left, right) => {
    const byPriority = PRIORITY_WEIGHT[right.priority] - PRIORITY_WEIGHT[left.priority];
    if (byPriority !== 0) return byPriority;

    const byCreated = left.created_at.localeCompare(right.created_at);
    if (byCreated !== 0) return byCreated;

    return left.id.localeCompare(right.id);
  });
}

export function groupTasksByDate(tasks: Task[]): Map<string, Task[]> {
  const map = new Map<string, Task[]>();

  for (const task of tasks) {
    if (!task.due_date) continue;
    const existing = map.get(task.due_date) ?? [];
    map.set(task.due_date, [...existing, task]);
  }

  for (const [key, list] of map) {
    map.set(key, calendarSortTasks(list));
  }

  return map;
}

export function filterTasksWithDueDate(tasks: Task[]): Task[] {
  return tasks.filter((task) => task.due_date != null && task.due_date !== "");
}
