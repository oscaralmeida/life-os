import type { Tag, TagCreate, TagListResponse, Task } from "../domain/types";
import { apiFetch } from "./client";

export async function listTags(): Promise<TagListResponse> {
  return apiFetch<TagListResponse>("/tags");
}

export async function createTag(input: TagCreate): Promise<Tag> {
  return apiFetch<Tag>("/tags", {
    method: "POST",
    body: JSON.stringify(input),
  });
}

export async function setTaskTags(taskId: string, tagIds: string[]): Promise<Task> {
  return apiFetch<Task>(`/tasks/${taskId}/tags`, {
    method: "PUT",
    body: JSON.stringify({ tag_ids: tagIds }),
  });
}
