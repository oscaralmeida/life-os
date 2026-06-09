import type { ReactNode } from "react";
import { sortTasks } from "../domain/taskSort";
import type { Goal, Task } from "../domain/types";
import { ErrorMessage } from "./ErrorMessage";
import { LoadingState } from "./LoadingState";
import { TaskEditForm } from "./TaskEditForm";
import { TaskItem } from "./TaskItem";

export interface TaskListProps {
  tasks: Task[];
  goals?: Goal[];
  onComplete?: (taskId: string) => void;
  onUncomplete?: (taskId: string) => void;
  onEdit?: (taskId: string) => void;
  onSaveEdit?: (
    taskId: string,
    data: {
      title: string;
      description: string;
      priority: Task["priority"];
      due_date: string | null;
      goal_id: string | null;
    },
  ) => void;
  onCancelEdit?: () => void;
  editingId?: string | null;
  completingId?: string | null;
  uncompletingId?: string | null;
  savingId?: string | null;
  editError?: string | null;
  isLoading?: boolean;
  error?: string | null;
  emptyMessage?: string;
  showCompleted?: boolean;
  renderEditExtras?: (taskId: string) => ReactNode;
}

export function TaskList({
  tasks,
  goals = [],
  onComplete,
  onUncomplete,
  onEdit,
  onSaveEdit,
  onCancelEdit,
  editingId = null,
  completingId = null,
  uncompletingId = null,
  savingId = null,
  editError = null,
  isLoading = false,
  error = null,
  emptyMessage = "Nenhuma tarefa pendente. Adicione uma acima.",
  showCompleted = false,
  renderEditExtras,
}: TaskListProps) {
  if (isLoading) {
    return <LoadingState message="Carregando tarefas…" />;
  }

  if (error) {
    return <ErrorMessage message={error} />;
  }

  const sorted = showCompleted ? tasks : sortTasks(tasks);

  if (sorted.length === 0) {
    return <p className="task-list-status">{emptyMessage}</p>;
  }

  return (
    <ul className="task-list">
      {sorted.map((task) =>
        editingId === task.id && onSaveEdit && onCancelEdit ? (
          <li key={task.id} className="task-item-editing">
            <TaskEditForm
              task={task}
              goals={goals}
              onSubmit={(data) => onSaveEdit(task.id, data)}
              onCancel={onCancelEdit}
              isSubmitting={savingId === task.id}
              serverError={editError}
            />
            {renderEditExtras?.(task.id)}
          </li>
        ) : (
          <TaskItem
            key={task.id}
            task={task}
            onComplete={onComplete}
            onUncomplete={onUncomplete}
            onEdit={onEdit}
            isCompleting={completingId === task.id}
            isUncompleting={uncompletingId === task.id}
            showCompleted={showCompleted}
          />
        ),
      )}
    </ul>
  );
}
