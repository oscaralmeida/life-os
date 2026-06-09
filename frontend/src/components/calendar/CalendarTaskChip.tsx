import type { Task } from "../../domain/types";

const PRIORITY_LABEL: Record<Task["priority"], string> = {
  high: "Alta",
  medium: "Média",
  low: "Baixa",
};

export interface CalendarTaskChipProps {
  task: Task;
  onClick: (task: Task) => void;
}

export function CalendarTaskChip({ task, onClick }: CalendarTaskChipProps) {
  const completed = task.status === "completed";

  return (
    <button
      type="button"
      className={`calendar-task-chip priority-${task.priority}${completed ? " calendar-task-chip--completed" : ""}`}
      onClick={() => onClick(task)}
      aria-label={`${completed ? "Concluída" : "Pendente"}: ${task.title}, prioridade ${PRIORITY_LABEL[task.priority]}`}
      data-testid={`calendar-task-${task.id}`}
    >
      <span className="calendar-task-chip-title">{task.title}</span>
    </button>
  );
}
