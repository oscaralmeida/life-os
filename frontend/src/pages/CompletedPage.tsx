import { useState } from "react";
import { ApiError } from "../api/client";
import { linkTaskToGoal, unlinkTaskFromGoal } from "../api/goals";
import { TaskList } from "../components/TaskList";
import { useGoals } from "../hooks/useGoals";
import { useCompletedTasks, useUncompleteTask, useUpdateTask } from "../hooks/useTasks";
import { useQueryClient } from "@tanstack/react-query";
import type { Priority } from "../domain/types";

async function syncTaskGoal(
  taskId: string,
  previousGoalId: string | null | undefined,
  newGoalId: string | null,
) {
  if ((previousGoalId ?? null) === newGoalId) return;
  if (newGoalId) {
    await linkTaskToGoal(taskId, newGoalId);
  } else {
    await unlinkTaskFromGoal(taskId);
  }
}

export function CompletedPage() {
  const queryClient = useQueryClient();
  const { data, isLoading, error, isError } = useCompletedTasks();
  const { data: goalsData } = useGoals();
  const uncompleteMutation = useUncompleteTask();
  const updateMutation = useUpdateTask();
  const [editError, setEditError] = useState<string | null>(null);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [isSavingEdit, setIsSavingEdit] = useState(false);

  const goals = goalsData?.items ?? [];

  const listError =
    isError && error instanceof ApiError
      ? error.message
      : isError
        ? "Não foi possível carregar as tarefas concluídas."
        : null;

  async function handleSaveEdit(
    taskId: string,
    input: {
      title: string;
      description: string;
      priority: Priority;
      due_date: string | null;
      goal_id: string | null;
    },
  ) {
    setEditError(null);
    setIsSavingEdit(true);
    const previousGoalId = data?.items.find((task) => task.id === taskId)?.goal_id;

    try {
      await updateMutation.mutateAsync({
        taskId,
        input: {
          title: input.title,
          description: input.description || null,
          priority: input.priority,
          due_date: input.due_date,
        },
      });
      await syncTaskGoal(taskId, previousGoalId, input.goal_id);
      queryClient.invalidateQueries({ queryKey: ["goals"] });
      queryClient.invalidateQueries({ queryKey: ["tasks", "completed"] });
      setEditingId(null);
    } catch (err) {
      if (err instanceof ApiError && err.isValidationError()) {
        const first = err.body.detail[0];
        setEditError(first?.msg ?? "Erro de validação");
      } else {
        setEditError("Não foi possível salvar a tarefa.");
      }
    } finally {
      setIsSavingEdit(false);
    }
  }

  return (
    <section className="completed-page">
      <h2>Tarefas concluídas</h2>
      <p className="page-description">Histórico de tarefas finalizadas. Você pode editá-las ou reabri-las.</p>

      <TaskList
        tasks={data?.items ?? []}
        goals={goals}
        onUncomplete={(id) => uncompleteMutation.mutate(id)}
        onEdit={(id) => {
          setEditError(null);
          setEditingId(id);
        }}
        onSaveEdit={handleSaveEdit}
        onCancelEdit={() => {
          setEditingId(null);
          setEditError(null);
        }}
        editingId={editingId}
        uncompletingId={uncompleteMutation.isPending ? uncompleteMutation.variables : null}
        savingId={isSavingEdit ? editingId : null}
        editError={editError}
        isLoading={isLoading}
        error={listError}
        emptyMessage="Nenhuma tarefa concluída ainda."
        showCompleted
      />
    </section>
  );
}
