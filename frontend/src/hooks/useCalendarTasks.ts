import { useQuery } from "@tanstack/react-query";
import { listCompletedTasks, listPendingTasks } from "../api/tasks";
import { getVisibleRange, type CalendarViewMode } from "../domain/calendar";
import { filterTasksWithDueDate, groupTasksByDate } from "../domain/calendarSort";
import type { Task, TaskFilters } from "../domain/types";

export const CALENDAR_TASKS_KEY = "calendar-tasks";

export interface CalendarTasksData {
  items: Task[];
  byDate: Map<string, Task[]>;
  range: { start: string; end: string };
}

export function useCalendarTasks(mode: CalendarViewMode, anchorDate: Date) {
  const range = getVisibleRange(mode, anchorDate);
  const filters: TaskFilters = {
    due_after: range.start,
    due_before: range.end,
    limit: 100,
  };

  return useQuery({
    queryKey: [CALENDAR_TASKS_KEY, mode, range.start, range.end],
    queryFn: async (): Promise<CalendarTasksData> => {
      const [pending, completed] = await Promise.all([
        listPendingTasks(filters),
        listCompletedTasks(filters),
      ]);
      const items = filterTasksWithDueDate([...pending.items, ...completed.items]);
      return {
        items,
        byDate: groupTasksByDate(items),
        range,
      };
    },
  });
}
