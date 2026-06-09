import type {
  Goal,
  GoalCreate,
  GoalDetail,
  GoalListResponse,
  GoalTaskListResponse,
  GoalUpdate,
  Task,
} from "../domain/types";
import { apiFetch } from "./client";

export async function listGoals(): Promise<GoalListResponse> {
  return apiFetch<GoalListResponse>("/goals");
}

export async function getGoal(goalId: string): Promise<GoalDetail> {
  return apiFetch<GoalDetail>(`/goals/${goalId}`);
}

export async function createGoal(input: GoalCreate): Promise<Goal> {
  return apiFetch<Goal>("/goals", {
    method: "POST",
    body: JSON.stringify(input),
  });
}

export async function updateGoal(goalId: string, input: GoalUpdate): Promise<Goal> {
  return apiFetch<Goal>(`/goals/${goalId}`, {
    method: "PATCH",
    body: JSON.stringify(input),
  });
}

export async function deleteGoal(goalId: string): Promise<void> {
  return apiFetch<void>(`/goals/${goalId}`, {
    method: "DELETE",
  });
}

export async function listGoalTasks(goalId: string): Promise<GoalTaskListResponse> {
  return apiFetch<GoalTaskListResponse>(`/goals/${goalId}/tasks`);
}

export async function linkTaskToGoal(taskId: string, goalId: string): Promise<Task> {
  return apiFetch<Task>(`/tasks/${taskId}/goal`, {
    method: "PUT",
    body: JSON.stringify({ goal_id: goalId }),
  });
}

export async function unlinkTaskFromGoal(taskId: string): Promise<Task> {
  return apiFetch<Task>(`/tasks/${taskId}/goal`, {
    method: "DELETE",
  });
}
