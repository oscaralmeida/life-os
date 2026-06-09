import type { Goal, Task } from "../domain/types";
import { GoalTaskList } from "./GoalTaskList";

export interface GoalCardProps {
  goal: Goal;
  tasks: Task[];
  isExpanded: boolean;
  onToggle: () => void;
  onDelete: (goalId: string) => void;
  onUnlinkTask: (taskId: string) => void;
  isDeleting?: boolean;
  unlinkingTaskId?: string | null;
  unlinkedTasks: Task[];
  onLinkTask: (taskId: string) => void;
  linkingTaskId?: string | null;
}

export function GoalCard({
  goal,
  tasks,
  isExpanded,
  onToggle,
  onDelete,
  onUnlinkTask,
  isDeleting = false,
  unlinkingTaskId = null,
  unlinkedTasks,
  onLinkTask,
  linkingTaskId = null,
}: GoalCardProps) {
  return (
    <article className="goal-card">
      <header className="goal-card-header">
        <button type="button" className="goal-card-toggle" onClick={onToggle} aria-expanded={isExpanded}>
          <h3 className="goal-card-title">{goal.title}</h3>
          <span className="goal-card-count">
            {goal.task_count} {goal.task_count === 1 ? "tarefa" : "tarefas"}
          </span>
        </button>
        <button
          type="button"
          className="btn-link btn-danger"
          disabled={isDeleting}
          onClick={() => onDelete(goal.id)}
          aria-label={`Excluir meta: ${goal.title}`}
        >
          {isDeleting ? "Excluindo…" : "Excluir"}
        </button>
      </header>

      {goal.description && <p className="goal-card-description">{goal.description}</p>}

      {isExpanded && (
        <GoalTaskList
          tasks={tasks}
          onUnlink={onUnlinkTask}
          unlinkingTaskId={unlinkingTaskId}
          unlinkedTasks={unlinkedTasks}
          onLink={onLinkTask}
          linkingTaskId={linkingTaskId}
        />
      )}
    </article>
  );
}
