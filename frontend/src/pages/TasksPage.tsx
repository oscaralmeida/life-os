import { useMemo, useState } from "react";
import { ApiError } from "../api/client";
import { linkTaskToGoal, unlinkTaskFromGoal } from "../api/goals";
import { SubtaskList } from "../components/SubtaskList";
import { TagSelector } from "../components/TagSelector";
import { TaskFilters } from "../components/TaskFilters";
import { TaskForm } from "../components/TaskForm";
import { TaskList } from "../components/TaskList";
import { useGoals } from "../hooks/useGoals";
import { useCreateSubtask, useDeleteSubtask, useSubtasks, useUpdateSubtask } from "../hooks/useSubtasks";
import { useCreateTag, useSetTaskTags, useTags } from "../hooks/useTags";
import { useCompleteTask, useCreateTask, usePendingTasks, useUpdateTask } from "../hooks/useTasks";
import type { Priority, Subtask, TaskFilters as TaskFiltersType } from "../domain/types";
import { useQueryClient } from "@tanstack/react-query";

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

const EMPTY_FILTERS: TaskFiltersType = {};

export function TasksPage() {
  const queryClient = useQueryClient();
  const [filters, setFilters] = useState<TaskFiltersType>(EMPTY_FILTERS);
  const activeFilters = useMemo(() => {
    const hasAny =
      (filters.priority?.length ?? 0) > 0 ||
      !!filters.due_before ||
      !!filters.due_after ||
      (filters.tag_id?.length ?? 0) > 0 ||
      !!filters.goal_id;
    return hasAny ? filters : undefined;
  }, [filters]);

  const { data, isLoading, error, isError } = usePendingTasks(activeFilters);
  const { data: goalsData } = useGoals();
  const { data: tagsData } = useTags();
  const createMutation = useCreateTask();
  const completeMutation = useCompleteTask();
  const updateMutation = useUpdateTask();
  const createTagMutation = useCreateTag();
  const setTagsMutation = useSetTaskTags();
  const [formError, setFormError] = useState<string | null>(null);
  const [editError, setEditError] = useState<string | null>(null);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [isSavingEdit, setIsSavingEdit] = useState(false);
  const [isCreating, setIsCreating] = useState(false);
  const [createTagIds, setCreateTagIds] = useState<string[]>([]);
  const [editTagIds, setEditTagIds] = useState<string[]>([]);
  const [togglingSubtaskId, setTogglingSubtaskId] = useState<string | null>(null);

  const goals = goalsData?.items ?? [];
  const tags = tagsData?.items ?? [];
  const { data: subtasksData } = useSubtasks(editingId);
  const createSubtaskMutation = useCreateSubtask(editingId ?? "");
  const updateSubtaskMutation = useUpdateSubtask(editingId ?? "");
  const deleteSubtaskMutation = useDeleteSubtask(editingId ?? "");

  const listError =
    isError && error instanceof ApiError
      ? error.message
      : isError
        ? "Não foi possível carregar as tarefas."
        : null;

  const hasActiveFilters =
    (filters.priority?.length ?? 0) > 0 ||
    !!filters.due_before ||
    !!filters.due_after ||
    (filters.tag_id?.length ?? 0) > 0 ||
    !!filters.goal_id;

  const emptyMessage = hasActiveFilters
    ? "Nenhuma tarefa corresponde aos filtros selecionados."
    : "Nenhuma tarefa pendente. Adicione uma acima.";

  async function handleCreate(input: {
    title: string;
    description: string;
    priority: Priority;
    due_date?: string | null;
    goal_id?: string | null;
  }) {
    setFormError(null);
    setIsCreating(true);

    try {
      const task = await createMutation.mutateAsync({
        title: input.title,
        description: input.description || null,
        priority: input.priority,
        due_date: input.due_date ?? null,
        goal_id: input.goal_id ?? null,
      });

      if (input.goal_id) {
        await linkTaskToGoal(task.id, input.goal_id);
      }

      if (createTagIds.length > 0) {
        await setTagsMutation.mutateAsync({ taskId: task.id, tagIds: createTagIds });
      }

      setCreateTagIds([]);
      queryClient.invalidateQueries({ queryKey: ["goals"] });
      queryClient.invalidateQueries({ queryKey: ["tasks", "pending"] });
    } catch (err) {
      if (err instanceof ApiError && err.isValidationError()) {
        const first = err.body.detail[0];
        setFormError(first?.msg ?? "Erro de validação");
      } else {
        setFormError("Não foi possível criar a tarefa.");
      }
    } finally {
      setIsCreating(false);
    }
  }

  function handleEditStart(taskId: string) {
    setEditError(null);
    setEditingId(taskId);
    const task = data?.items.find((t) => t.id === taskId);
    setEditTagIds(task?.tags?.map((tag) => tag.id) ?? []);
  }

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
      await setTagsMutation.mutateAsync({ taskId, tagIds: editTagIds });
      queryClient.invalidateQueries({ queryKey: ["goals"] });
      queryClient.invalidateQueries({ queryKey: ["tasks", "pending"] });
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

  function handleCreateTagForEdit(name: string) {
    createTagMutation.mutate(
      { name },
      {
        onSuccess: (tag) => {
          setEditTagIds((prev) => [...prev, tag.id]);
        },
      },
    );
  }

  function handleCreateTagForCreate(name: string) {
    createTagMutation.mutate(
      { name },
      {
        onSuccess: (tag) => {
          setCreateTagIds((prev) => [...prev, tag.id]);
        },
      },
    );
  }

  function handleToggleSubtask(subtask: Subtask) {
    setTogglingSubtaskId(subtask.id);
    updateSubtaskMutation.mutate(
      {
        subtaskId: subtask.id,
        input: { status: subtask.status === "completed" ? "pending" : "completed" },
      },
      { onSettled: () => setTogglingSubtaskId(null) },
    );
  }

  function renderEditExtras(taskId: string) {
    if (editingId !== taskId) return null;

    return (
      <div className="task-edit-extras">
        <TagSelector
          tags={tags}
          selectedIds={editTagIds}
          onChange={setEditTagIds}
          onCreateTag={handleCreateTagForEdit}
          isCreating={createTagMutation.isPending}
        />
        <SubtaskList
          subtasks={subtasksData?.items ?? []}
          onAdd={(title) => createSubtaskMutation.mutate({ title })}
          onToggleComplete={handleToggleSubtask}
          onDelete={(id) => deleteSubtaskMutation.mutate(id)}
          isAdding={createSubtaskMutation.isPending}
          togglingId={togglingSubtaskId}
          deletingId={deleteSubtaskMutation.isPending ? deleteSubtaskMutation.variables : null}
        />
      </div>
    );
  }

  return (
    <section className="tasks-page">
      <h2>Tarefas pendentes</h2>

      <TaskFilters
        filters={filters}
        tags={tags}
        goals={goals}
        onChange={setFilters}
        onClear={() => setFilters(EMPTY_FILTERS)}
      />

      <TaskForm
        goals={goals}
        tags={tags}
        selectedTagIds={createTagIds}
        onTagIdsChange={setCreateTagIds}
        onCreateTag={handleCreateTagForCreate}
        isCreatingTag={createTagMutation.isPending}
        onSubmit={handleCreate}
        isSubmitting={isCreating || createMutation.isPending}
        serverError={formError}
      />

      <TaskList
        tasks={data?.items ?? []}
        goals={goals}
        onComplete={(id) => completeMutation.mutate(id)}
        onEdit={handleEditStart}
        onSaveEdit={handleSaveEdit}
        onCancelEdit={() => {
          setEditingId(null);
          setEditError(null);
        }}
        editingId={editingId}
        completingId={completeMutation.isPending ? completeMutation.variables : null}
        savingId={isSavingEdit ? editingId : null}
        editError={editError}
        isLoading={isLoading}
        error={listError}
        emptyMessage={emptyMessage}
        renderEditExtras={renderEditExtras}
      />
    </section>
  );
}
