import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  createGoal,
  deleteGoal,
  getGoal,
  linkTaskToGoal,
  listGoalTasks,
  listGoals,
  unlinkTaskFromGoal,
  updateGoal,
} from "../api/goals";
import type { GoalCreate, GoalUpdate } from "../domain/types";

const GOALS_QUERY_KEY = ["goals"] as const;
const TASKS_PENDING_KEY = ["tasks", "pending"] as const;

export function useGoals() {
  return useQuery({
    queryKey: GOALS_QUERY_KEY,
    queryFn: listGoals,
  });
}

export function useGoal(goalId: string | null) {
  return useQuery({
    queryKey: [...GOALS_QUERY_KEY, goalId],
    queryFn: () => getGoal(goalId!),
    enabled: goalId != null,
  });
}

export function useGoalTasks(goalId: string | null) {
  return useQuery({
    queryKey: [...GOALS_QUERY_KEY, goalId, "tasks"],
    queryFn: () => listGoalTasks(goalId!),
    enabled: goalId != null,
  });
}

export function useCreateGoal() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (input: GoalCreate) => createGoal(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: GOALS_QUERY_KEY });
    },
  });
}

export function useUpdateGoal() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ goalId, input }: { goalId: string; input: GoalUpdate }) =>
      updateGoal(goalId, input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: GOALS_QUERY_KEY });
    },
  });
}

export function useDeleteGoal() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (goalId: string) => deleteGoal(goalId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: GOALS_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: TASKS_PENDING_KEY });
    },
  });
}

export function useLinkTaskToGoal() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ taskId, goalId }: { taskId: string; goalId: string }) =>
      linkTaskToGoal(taskId, goalId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: GOALS_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: TASKS_PENDING_KEY });
    },
  });
}

export function useUnlinkTaskFromGoal() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (taskId: string) => unlinkTaskFromGoal(taskId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: GOALS_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: TASKS_PENDING_KEY });
    },
  });
}
