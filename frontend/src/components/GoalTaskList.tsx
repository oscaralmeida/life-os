import type { Task } from "../domain/types";

const PRIORITY_LABELS: Record<Task["priority"], string> = {
  high: "Alta",
  medium: "Média",
  low: "Baixa",
};

export interface GoalTaskListProps {
  tasks: Task[];
  onUnlink: (taskId: string) => void;
  unlinkingTaskId?: string | null;
  unlinkedTasks: Task[];
  onLink: (taskId: string) => void;
  linkingTaskId?: string | null;
}

export function GoalTaskList({
  tasks,
  onUnlink,
  unlinkingTaskId = null,
  unlinkedTasks,
  onLink,
  linkingTaskId = null,
}: GoalTaskListProps) {
  return (
    <div className="goal-task-list">
      <h4 className="goal-task-list-title">Tarefas vinculadas</h4>

      {tasks.length === 0 ? (
        <p className="goal-task-list-empty">Nenhuma tarefa vinculada a esta meta.</p>
      ) : (
        <ul className="goal-linked-tasks">
          {tasks.map((task) => (
            <li key={task.id} className="goal-linked-task">
              <span className="goal-linked-task-title">{task.title}</span>
              <span className={`task-priority priority-${task.priority}`}>
                {PRIORITY_LABELS[task.priority]}
              </span>
              <button
                type="button"
                className="btn-link"
                disabled={unlinkingTaskId === task.id}
                onClick={() => onUnlink(task.id)}
              >
                {unlinkingTaskId === task.id ? "Desvinculando…" : "Desvincular"}
              </button>
            </li>
          ))}
        </ul>
      )}

      {unlinkedTasks.length > 0 && (
        <div className="goal-link-section">
          <label className="field">
            <span>Vincular tarefa existente</span>
            <select
              defaultValue=""
              onChange={(e) => {
                const taskId = e.target.value;
                if (taskId) {
                  onLink(taskId);
                  e.target.value = "";
                }
              }}
              disabled={linkingTaskId != null}
            >
              <option value="" disabled>
                Selecione uma tarefa…
              </option>
              {unlinkedTasks.map((task) => (
                <option key={task.id} value={task.id}>
                  {task.title}
                </option>
              ))}
            </select>
          </label>
        </div>
      )}
    </div>
  );
}
