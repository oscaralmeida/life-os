import type { Task, TaskCreate, TaskFilters, TaskListResponse, TaskUpdate } from "../domain/types";
import { apiFetch } from "./client";

function buildQuery(filters?: TaskFilters): string {
  if (!filters) return "";
  const params = new URLSearchParams();
  filters.priority?.forEach((p) => params.append("priority", p));
  if (filters.due_before) params.set("due_before", filters.due_before);
  if (filters.due_after) params.set("due_after", filters.due_after);
  filters.tag_id?.forEach((id) => params.append("tag_id", id));
  if (filters.goal_id) params.set("goal_id", filters.goal_id);
  if (filters.limit != null) params.set("limit", String(filters.limit));
  const qs = params.toString();
  return qs ? `?${qs}` : "";
}

export async function listPendingTasks(filters?: TaskFilters): Promise<TaskListResponse> {
  return apiFetch<TaskListResponse>(`/tasks${buildQuery(filters)}`);
}

export async function listCompletedTasks(filters?: TaskFilters): Promise<TaskListResponse> {
  return apiFetch<TaskListResponse>(`/tasks/completed${buildQuery(filters)}`);
}

export async function getTask(taskId: string): Promise<Task> {
  return apiFetch<Task>(`/tasks/${taskId}`);
}

export async function createTask(input: TaskCreate): Promise<Task> {
  return apiFetch<Task>("/tasks", {
    method: "POST",
    body: JSON.stringify(input),
  });
}

export async function updateTask(taskId: string, input: TaskUpdate): Promise<Task> {
  return apiFetch<Task>(`/tasks/${taskId}`, {
    method: "PATCH",
    body: JSON.stringify(input),
  });
}

export async function completeTask(taskId: string): Promise<Task> {
  return apiFetch<Task>(`/tasks/${taskId}/complete`, {
    method: "PATCH",
  });
}

export async function uncompleteTask(taskId: string): Promise<Task> {
  return apiFetch<Task>(`/tasks/${taskId}/uncomplete`, {
    method: "PATCH",
  });
}
