import { describe, expect, it } from "vitest";
import {
  getDayRange,
  getMonthGridDays,
  getMonthRange,
  getWeekDays,
  getWeekRange,
  navigatePeriod,
  parseDateKey,
  toDateKey,
  WEEK_STARTS_ON,
} from "../../src/domain/calendar";
import { addDays, endOfWeek, getDay, startOfWeek } from "date-fns";

const JUNE_2026 = new Date(2026, 5, 15);

describe("calendar domain", () => {
  it("getMonthRange retorna primeiro e último dia do mês", () => {
    expect(getMonthRange(JUNE_2026)).toEqual({
      start: "2026-06-01",
      end: "2026-06-30",
    });
  });

  it("getWeekRange usa segunda como início da semana", () => {
    const range = getWeekRange(JUNE_2026);
    expect(range.start).toBe("2026-06-15");
    expect(range.end).toBe("2026-06-21");
    expect(getDay(parseDateKey(range.start))).toBe(1);
  });

  it("getDayRange retorna o mesmo dia", () => {
    expect(getDayRange(JUNE_2026)).toEqual({
      start: "2026-06-15",
      end: "2026-06-15",
    });
  });

  it("getMonthGridDays inclui dias de padding da grade", () => {
    const days = getMonthGridDays(new Date(2026, 5, 1));
    expect(days.length % 7).toBe(0);
    expect(toDateKey(days[0])).toBe("2026-06-01");
  });

  it("getWeekDays retorna 7 dias", () => {
    expect(getWeekDays(JUNE_2026)).toHaveLength(7);
  });

  it("navigatePeriod avança mês, semana e dia", () => {
    expect(toDateKey(navigatePeriod("month", JUNE_2026, 1))).toBe("2026-07-15");
    expect(toDateKey(navigatePeriod("week", JUNE_2026, 1))).toBe("2026-06-22");
    expect(toDateKey(navigatePeriod("day", JUNE_2026, 1))).toBe("2026-06-16");
  });

  it("navega virada de ano dezembro → janeiro", () => {
    const december = new Date(2026, 11, 15);
    expect(toDateKey(navigatePeriod("month", december, 1))).toBe("2027-01-15");
    expect(toDateKey(navigatePeriod("week", december, 1))).toBe("2026-12-22");
    expect(toDateKey(addDays(december, 20))).toBe("2027-01-04");
  });

  it("semana ISO começa na segunda", () => {
    const start = startOfWeek(JUNE_2026, { weekStartsOn: WEEK_STARTS_ON });
    const end = endOfWeek(JUNE_2026, { weekStartsOn: WEEK_STARTS_ON });
    expect(getDay(start)).toBe(1);
    expect(getDay(end)).toBe(0);
  });
});
