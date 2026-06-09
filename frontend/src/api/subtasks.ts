import type { Subtask, SubtaskCreate, SubtaskListResponse, SubtaskUpdate } from "../domain/types";
import { apiFetch } from "./client";

export async function listSubtasks(taskId: string): Promise<SubtaskListResponse> {
  return apiFetch<SubtaskListResponse>(`/tasks/${taskId}/subtasks`);
}

export async function createSubtask(taskId: string, input: SubtaskCreate): Promise<Subtask> {
  return apiFetch<Subtask>(`/tasks/${taskId}/subtasks`, {
    method: "POST",
    body: JSON.stringify(input),
  });
}

export async function updateSubtask(subtaskId: string, input: SubtaskUpdate): Promise<Subtask> {
  return apiFetch<Subtask>(`/subtasks/${subtaskId}`, {
    method: "PATCH",
    body: JSON.stringify(input),
  });
}

export async function deleteSubtask(subtaskId: string): Promise<void> {
  await apiFetch<void>(`/subtasks/${subtaskId}`, { method: "DELETE" });
}
