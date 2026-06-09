import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  completeTask,
  createTask,
  listCompletedTasks,
  listPendingTasks,
  uncompleteTask,
  updateTask,
} from "../api/tasks";
import type { TaskCreate, TaskFilters, TaskListResponse, TaskUpdate } from "../domain/types";
import { sortTasks } from "../domain/taskSort";
import { CALENDAR_TASKS_KEY } from "./useCalendarTasks";

const TASKS_PENDING_KEY = ["tasks", "pending"] as const;
const TASKS_COMPLETED_KEY = ["tasks", "completed"] as const;

function invalidateCalendarTasks(queryClient: ReturnType<typeof useQueryClient>) {
  queryClient.invalidateQueries({ queryKey: [CALENDAR_TASKS_KEY] });
}

export function usePendingTasks(filters?: TaskFilters) {
  return useQuery({
    queryKey: filters ? [...TASKS_PENDING_KEY, filters] : TASKS_PENDING_KEY,
    queryFn: () => listPendingTasks(filters),
  });
}

export function useCompletedTasks() {
  return useQuery({
    queryKey: TASKS_COMPLETED_KEY,
    queryFn: () => listCompletedTasks(),
  });
}

export function useCreateTask() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (input: TaskCreate) => createTask(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: TASKS_PENDING_KEY });
      invalidateCalendarTasks(queryClient);
    },
  });
}

export function useUpdateTask() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ taskId, input }: { taskId: string; input: TaskUpdate }) =>
      updateTask(taskId, input),
    onSuccess: (updated) => {
      queryClient.setQueryData(TASKS_PENDING_KEY, (current: TaskListResponse | undefined) => {
        if (!current) return current;
        const items = current.items.map((task) => (task.id === updated.id ? updated : task));
        return { ...current, items: sortTasks(items) };
      });
      queryClient.invalidateQueries({ queryKey: TASKS_PENDING_KEY });
      queryClient.invalidateQueries({ queryKey: TASKS_COMPLETED_KEY });
      invalidateCalendarTasks(queryClient);
    },
  });
}

export function useCompleteTask() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (taskId: string) => completeTask(taskId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: TASKS_PENDING_KEY });
      queryClient.invalidateQueries({ queryKey: TASKS_COMPLETED_KEY });
      invalidateCalendarTasks(queryClient);
    },
  });
}

export function useUncompleteTask() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (taskId: string) => uncompleteTask(taskId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: TASKS_PENDING_KEY });
      queryClient.invalidateQueries({ queryKey: TASKS_COMPLETED_KEY });
      invalidateCalendarTasks(queryClient);
    },
  });
}
