import { TaskEditForm } from "../TaskEditForm";
import { TaskForm } from "../TaskForm";
import type { Goal, Priority, Task } from "../../domain/types";

export type CalendarPanelMode = "create" | "edit" | null;

export interface CalendarTaskPanelProps {
  mode: CalendarPanelMode;
  selectedDate: string | null;
  selectedTask: Task | null;
  goals?: Goal[];
  onCreate: (data: {
    title: string;
    description: string;
    priority: Priority;
    due_date?: string | null;
    goal_id?: string | null;
  }) => void;
  onUpdate: (data: {
    title: string;
    description: string;
    priority: Priority;
    due_date: string | null;
    goal_id: string | null;
  }) => void;
  onComplete?: (taskId: string) => void;
  onClose: () => void;
  isSubmitting?: boolean;
  serverError?: string | null;
}

export function CalendarTaskPanel({
  mode,
  selectedDate,
  selectedTask,
  goals = [],
  onCreate,
  onUpdate,
  onComplete,
  onClose,
  isSubmitting = false,
  serverError,
}: CalendarTaskPanelProps) {
  if (!mode) return null;

  return (
    <div className="calendar-panel-overlay" data-testid="calendar-task-panel">
      <div className="calendar-panel-backdrop" onClick={onClose} aria-hidden="true" />
      <div className="calendar-panel" role="dialog" aria-modal="true">
        <button
          type="button"
          className="calendar-panel-close"
          aria-label="Fechar painel"
          onClick={onClose}
        >
          ×
        </button>

        {mode === "create" && (
          <TaskForm
            key={`create-${selectedDate ?? "none"}`}
            goals={goals}
            initialDueDate={selectedDate}
            onSubmit={onCreate}
            isSubmitting={isSubmitting}
            serverError={serverError}
          />
        )}

        {mode === "edit" && selectedTask && (
          <>
            <TaskEditForm
              task={selectedTask}
              goals={goals}
              onSubmit={onUpdate}
              onCancel={onClose}
              isSubmitting={isSubmitting}
              serverError={serverError}
            />
            {selectedTask.status === "pending" && onComplete && (
              <button
                type="button"
                className="btn-secondary calendar-complete-btn"
                disabled={isSubmitting}
                onClick={() => onComplete(selectedTask.id)}
              >
                Concluir tarefa
              </button>
            )}
          </>
        )}
      </div>
    </div>
  );
}
