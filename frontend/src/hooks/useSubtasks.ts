import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { createSubtask, deleteSubtask, listSubtasks, updateSubtask } from "../api/subtasks";
import type { SubtaskCreate, SubtaskUpdate } from "../domain/types";

export function useSubtasks(taskId: string | null) {
  return useQuery({
    queryKey: ["subtasks", taskId],
    queryFn: () => listSubtasks(taskId!),
    enabled: !!taskId,
  });
}

export function useCreateSubtask(taskId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (input: SubtaskCreate) => createSubtask(taskId, input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["subtasks", taskId] });
      queryClient.invalidateQueries({ queryKey: ["tasks", "pending"] });
    },
  });
}

export function useUpdateSubtask(taskId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ subtaskId, input }: { subtaskId: string; input: SubtaskUpdate }) =>
      updateSubtask(subtaskId, input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["subtasks", taskId] });
      queryClient.invalidateQueries({ queryKey: ["tasks", "pending"] });
    },
  });
}

export function useDeleteSubtask(taskId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (subtaskId: string) => deleteSubtask(subtaskId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["subtasks", taskId] });
      queryClient.invalidateQueries({ queryKey: ["tasks", "pending"] });
    },
  });
}
