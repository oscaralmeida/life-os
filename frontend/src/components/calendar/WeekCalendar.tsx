import {
  formatDayNumber,
  formatWeekdayShort,
  getWeekDays,
  isToday,
  toDateKey,
} from "../../domain/calendar";
import type { Task } from "../../domain/types";
import { CalendarTaskChip } from "./CalendarTaskChip";

export interface WeekCalendarProps {
  anchorDate: Date;
  tasksByDate: Map<string, Task[]>;
  onDayClick: (dateKey: string) => void;
  onTaskClick: (task: Task) => void;
}

export function WeekCalendar({
  anchorDate,
  tasksByDate,
  onDayClick,
  onTaskClick,
}: WeekCalendarProps) {
  const days = getWeekDays(anchorDate);

  return (
    <div className="week-calendar" data-testid="week-calendar">
      {days.map((day) => {
        const dateKey = toDateKey(day);
        const tasks = tasksByDate.get(dateKey) ?? [];
        const today = isToday(day);

        return (
          <section
            key={dateKey}
            className={`week-calendar-day${today ? " week-calendar-day--today" : ""}`}
          >
            <button
              type="button"
              className="week-calendar-day-header"
              onClick={() => onDayClick(dateKey)}
            >
              <span className="week-calendar-weekday">{formatWeekdayShort(day)}</span>
              <span className="week-calendar-day-number">{formatDayNumber(day)}</span>
            </button>
            <div className="week-calendar-tasks">
              {tasks.map((task) => (
                <CalendarTaskChip key={task.id} task={task} onClick={onTaskClick} />
              ))}
              {tasks.length === 0 && (
                <p className="week-calendar-empty">Sem tarefas</p>
              )}
            </div>
          </section>
        );
      })}
    </div>
  );
}
