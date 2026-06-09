import { useMemo, useState } from "react";
import { ApiError } from "../api/client";
import { ErrorMessage } from "../components/ErrorMessage";
import { GoalCard } from "../components/GoalCard";
import { GoalForm } from "../components/GoalForm";
import { LoadingState } from "../components/LoadingState";
import {
  useCreateGoal,
  useDeleteGoal,
  useGoalTasks,
  useGoals,
  useLinkTaskToGoal,
  useUnlinkTaskFromGoal,
} from "../hooks/useGoals";
import { usePendingTasks } from "../hooks/useTasks";

export function GoalsPage() {
  const { data: goalsData, isLoading, error, isError } = useGoals();
  const { data: pendingData } = usePendingTasks();
  const createMutation = useCreateGoal();
  const deleteMutation = useDeleteGoal();
  const linkMutation = useLinkTaskToGoal();
  const unlinkMutation = useUnlinkTaskFromGoal();
  const [formError, setFormError] = useState<string | null>(null);
  const [expandedGoalId, setExpandedGoalId] = useState<string | null>(null);
  const [linkingForGoalId, setLinkingForGoalId] = useState<string | null>(null);

  const { data: goalTasksData } = useGoalTasks(expandedGoalId);

  const listError =
    isError && error instanceof ApiError
      ? error.message
      : isError
        ? "Não foi possível carregar as metas."
        : null;

  const unlinkedTasks = useMemo(
    () => (pendingData?.items ?? []).filter((task) => !task.goal_id),
    [pendingData],
  );

  function handleCreate(input: { title: string; description: string }) {
    setFormError(null);
    createMutation.mutate(
      { title: input.title, description: input.description || null },
      {
        onError: (err) => {
          if (err instanceof ApiError && err.isValidationError()) {
            const first = err.body.detail[0];
            setFormError(first?.msg ?? "Erro de validação");
          } else {
            setFormError("Não foi possível criar a meta.");
          }
        },
      },
    );
  }

  function handleLinkTask(goalId: string, taskId: string) {
    setLinkingForGoalId(goalId);
    linkMutation.mutate(
      { taskId, goalId },
      { onSettled: () => setLinkingForGoalId(null) },
    );
  }

  const goals = goalsData?.items ?? [];

  return (
    <section className="goals-page">
      <h2>Metas</h2>
      <p className="page-description">
        Objetivos de longo prazo. Vincule tarefas para acompanhar o progresso.
      </p>

      <GoalForm
        onSubmit={handleCreate}
        isSubmitting={createMutation.isPending}
        serverError={formError}
      />

      {isLoading && <LoadingState message="Carregando metas…" />}

      {listError && <ErrorMessage message={listError} />}

      {!isLoading && !listError && goals.length === 0 && (
        <p className="task-list-status">Nenhuma meta cadastrada. Adicione uma acima.</p>
      )}

      <div className="goal-list">
        {goals.map((goal) => (
          <GoalCard
            key={goal.id}
            goal={goal}
            tasks={expandedGoalId === goal.id ? (goalTasksData?.items ?? []) : []}
            isExpanded={expandedGoalId === goal.id}
            onToggle={() => setExpandedGoalId((current) => (current === goal.id ? null : goal.id))}
            onDelete={(id) => deleteMutation.mutate(id)}
            onUnlinkTask={(taskId) => unlinkMutation.mutate(taskId)}
            isDeleting={deleteMutation.isPending && deleteMutation.variables === goal.id}
            unlinkingTaskId={unlinkMutation.isPending ? unlinkMutation.variables : null}
            unlinkedTasks={unlinkedTasks}
            onLinkTask={(taskId) => handleLinkTask(goal.id, taskId)}
            linkingTaskId={linkingForGoalId === goal.id && linkMutation.isPending ? linkMutation.variables?.taskId : null}
          />
        ))}
      </div>
    </section>
  );
}
