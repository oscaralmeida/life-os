import {
  addDays,
  addMonths,
  addWeeks,
  eachDayOfInterval,
  endOfMonth,
  endOfWeek,
  format,
  isSameDay,
  isSameMonth,
  isToday,
  startOfMonth,
  startOfWeek,
  type Locale,
} from "date-fns";
import { ptBR } from "date-fns/locale";

export type CalendarViewMode = "month" | "week" | "day";

export interface DateRange {
  start: string;
  end: string;
}

export const CALENDAR_LOCALE: Locale = ptBR;
export const WEEK_STARTS_ON = 1 as const;

export function toDateKey(date: Date): string {
  return format(date, "yyyy-MM-dd");
}

export function parseDateKey(key: string): Date {
  const [year, month, day] = key.split("-").map(Number);
  return new Date(year, month - 1, day);
}

export function getMonthRange(anchor: Date): DateRange {
  return {
    start: toDateKey(startOfMonth(anchor)),
    end: toDateKey(endOfMonth(anchor)),
  };
}

export function getWeekRange(anchor: Date): DateRange {
  const start = startOfWeek(anchor, { weekStartsOn: WEEK_STARTS_ON });
  const end = endOfWeek(anchor, { weekStartsOn: WEEK_STARTS_ON });
  return { start: toDateKey(start), end: toDateKey(end) };
}

export function getDayRange(anchor: Date): DateRange {
  const key = toDateKey(anchor);
  return { start: key, end: key };
}

export function getVisibleRange(mode: CalendarViewMode, anchor: Date): DateRange {
  switch (mode) {
    case "month":
      return getMonthRange(anchor);
    case "week":
      return getWeekRange(anchor);
    case "day":
      return getDayRange(anchor);
  }
}

export function getMonthGridDays(anchor: Date): Date[] {
  const monthStart = startOfMonth(anchor);
  const monthEnd = endOfMonth(anchor);
  const gridStart = startOfWeek(monthStart, { weekStartsOn: WEEK_STARTS_ON });
  const gridEnd = endOfWeek(monthEnd, { weekStartsOn: WEEK_STARTS_ON });
  return eachDayOfInterval({ start: gridStart, end: gridEnd });
}

export function getWeekDays(anchor: Date): Date[] {
  const start = startOfWeek(anchor, { weekStartsOn: WEEK_STARTS_ON });
  const end = endOfWeek(anchor, { weekStartsOn: WEEK_STARTS_ON });
  return eachDayOfInterval({ start, end });
}

export function formatPeriodLabel(mode: CalendarViewMode, anchor: Date): string {
  switch (mode) {
    case "month":
      return format(anchor, "MMMM 'de' yyyy", { locale: CALENDAR_LOCALE });
    case "week": {
      const start = startOfWeek(anchor, { weekStartsOn: WEEK_STARTS_ON });
      const end = endOfWeek(anchor, { weekStartsOn: WEEK_STARTS_ON });
      const sameMonth = isSameMonth(start, end);
      const startLabel = format(start, sameMonth ? "d" : "d MMM", { locale: CALENDAR_LOCALE });
      const endLabel = format(end, "d MMM yyyy", { locale: CALENDAR_LOCALE });
      return `${startLabel} – ${endLabel}`;
    }
    case "day":
      return format(anchor, "EEEE, d 'de' MMMM 'de' yyyy", { locale: CALENDAR_LOCALE });
  }
}

export function formatWeekdayShort(date: Date): string {
  return format(date, "EEE", { locale: CALENDAR_LOCALE });
}

export function formatDayNumber(date: Date): string {
  return format(date, "d");
}

export function navigatePeriod(
  mode: CalendarViewMode,
  anchor: Date,
  direction: -1 | 1,
): Date {
  switch (mode) {
    case "month":
      return addMonths(anchor, direction);
    case "week":
      return addWeeks(anchor, direction);
    case "day":
      return addDays(anchor, direction);
  }
}

export function getInitialViewMode(): CalendarViewMode {
  if (typeof window === "undefined") return "month";
  if (window.innerWidth < 480) return "day";
  if (window.innerWidth < 768) return "week";
  return "month";
}

export { isSameDay, isSameMonth, isToday };
