import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { createTag, listTags, setTaskTags } from "../api/tags";
import type { TagCreate } from "../domain/types";

const TAGS_KEY = ["tags"] as const;

export function useTags() {
  return useQuery({
    queryKey: TAGS_KEY,
    queryFn: listTags,
  });
}

export function useCreateTag() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (input: TagCreate) => createTag(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: TAGS_KEY });
    },
  });
}

export function useSetTaskTags() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ taskId, tagIds }: { taskId: string; tagIds: string[] }) =>
      setTaskTags(taskId, tagIds),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["tasks", "pending"] });
    },
  });
}
