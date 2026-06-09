import {
  formatDayNumber,
  formatWeekdayShort,
  getMonthGridDays,
  isSameMonth,
  isToday,
  toDateKey,
} from "../../domain/calendar";
import type { Task } from "../../domain/types";
import { CalendarTaskChip } from "./CalendarTaskChip";

const MAX_VISIBLE_TASKS = 3;
const WEEKDAY_HEADERS = [0, 1, 2, 3, 4, 5, 6].map((offset) => {
  const date = new Date(2026, 5, 1 + offset);
  return formatWeekdayShort(date);
});

export interface MonthCalendarProps {
  anchorDate: Date;
  tasksByDate: Map<string, Task[]>;
  onDayClick: (dateKey: string) => void;
  onTaskClick: (task: Task) => void;
}

export function MonthCalendar({
  anchorDate,
  tasksByDate,
  onDayClick,
  onTaskClick,
}: MonthCalendarProps) {
  const days = getMonthGridDays(anchorDate);

  return (
    <div className="month-calendar" data-testid="month-calendar">
      <div className="month-calendar-header" role="row">
        {WEEKDAY_HEADERS.map((label) => (
          <div key={label} className="month-calendar-weekday" role="columnheader">
            {label}
          </div>
        ))}
      </div>
      <div className="month-calendar-grid" role="grid">
        {days.map((day) => {
          const dateKey = toDateKey(day);
          const tasks = tasksByDate.get(dateKey) ?? [];
          const visible = tasks.slice(0, MAX_VISIBLE_TASKS);
          const overflow = tasks.length - visible.length;
          const outsideMonth = !isSameMonth(day, anchorDate);
          const today = isToday(day);

          return (
            <div
              key={dateKey}
              role="gridcell"
              className={`month-calendar-cell${outsideMonth ? " month-calendar-cell--outside" : ""}${today ? " month-calendar-cell--today" : ""}`}
              tabIndex={0}
              aria-label={`${formatDayNumber(day)}${today ? ", hoje" : ""}`}
              onClick={() => onDayClick(dateKey)}
              onKeyDown={(event) => {
                if (event.key === "Enter" || event.key === " ") {
                  event.preventDefault();
                  onDayClick(dateKey);
                }
              }}
            >
              <span className="month-calendar-day-number">{formatDayNumber(day)}</span>
              <div className="month-calendar-tasks">
                {visible.map((task) => (
                  <span
                    key={task.id}
                    className="month-calendar-chip-wrap"
                    onClick={(event) => event.stopPropagation()}
                    onKeyDown={(event) => event.stopPropagation()}
                  >
                    <CalendarTaskChip task={task} onClick={onTaskClick} />
                  </span>
                ))}
                {overflow > 0 && (
                  <span className="month-calendar-overflow">+{overflow} tarefas</span>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
