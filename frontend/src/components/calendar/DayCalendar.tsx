import { formatPeriodLabel, toDateKey } from "../../domain/calendar";
import type { Task } from "../../domain/types";
import { CalendarTaskChip } from "./CalendarTaskChip";

export interface DayCalendarProps {
  anchorDate: Date;
  tasksByDate: Map<string, Task[]>;
  onDayClick: (dateKey: string) => void;
  onTaskClick: (task: Task) => void;
}

export function DayCalendar({
  anchorDate,
  tasksByDate,
  onDayClick,
  onTaskClick,
}: DayCalendarProps) {
  const dateKey = toDateKey(anchorDate);
  const tasks = tasksByDate.get(dateKey) ?? [];

  return (
    <div className="day-calendar" data-testid="day-calendar">
      <button
        type="button"
        className="day-calendar-add"
        onClick={() => onDayClick(dateKey)}
      >
        + Adicionar tarefa em {formatPeriodLabel("day", anchorDate)}
      </button>
      <div className="day-calendar-tasks">
        {tasks.length === 0 ? (
          <p className="day-calendar-empty">Nenhuma tarefa com vencimento neste dia.</p>
        ) : (
          tasks.map((task) => (
            <CalendarTaskChip key={task.id} task={task} onClick={onTaskClick} />
          ))
        )}
      </div>
    </div>
  );
}
