import { describe, expect, it } from "vitest";
import { calendarSortTasks, filterTasksWithDueDate, groupTasksByDate } from "../../src/domain/calendarSort";
import type { Task } from "../../src/domain/types";

const NOW = "2026-06-01T00:00:00Z";

function task(
  id: string,
  priority: Task["priority"],
  dueDate: string | null,
  createdAt: string,
  status: Task["status"] = "pending",
): Task {
  return {
    id,
    title: `Tarefa ${id}`,
    priority,
    due_date: dueDate,
    status,
    created_at: createdAt,
    updated_at: NOW,
  };
}

function id(suffix: string): string {
  return `00000000-0000-4000-8000-${suffix.padStart(12, "0")}`;
}

describe("calendarSort", () => {
  it("ordena intradiária por prioridade e criação", () => {
    const highOld = task(id("1"), "high", "2026-06-10", "2026-06-01T08:00:00Z");
    const highNew = task(id("2"), "high", "2026-06-10", "2026-06-01T10:00:00Z");
    const low = task(id("3"), "low", "2026-06-10", "2026-06-01T07:00:00Z");

    expect(calendarSortTasks([low, highNew, highOld])).toEqual([highOld, highNew, low]);
  });

  it("groupTasksByDate agrupa e ordena por dia", () => {
    const day1a = task(id("10"), "medium", "2026-06-10", "2026-06-01T09:00:00Z");
    const day1b = task(id("11"), "high", "2026-06-10", "2026-06-01T10:00:00Z");
    const day2 = task(id("12"), "low", "2026-06-12", "2026-06-01T11:00:00Z");
    const noDue = task(id("13"), "high", null, "2026-06-01T12:00:00Z");

    const grouped = groupTasksByDate([day1a, day2, day1b, noDue]);

    expect(grouped.get("2026-06-10")).toEqual([day1b, day1a]);
    expect(grouped.get("2026-06-12")).toEqual([day2]);
    expect(grouped.has("")).toBe(false);
  });

  it("filterTasksWithDueDate exclui tarefas sem prazo", () => {
    const withDue = task(id("20"), "medium", "2026-06-10", NOW);
    const withoutDue = task(id("21"), "medium", null, NOW);

    expect(filterTasksWithDueDate([withDue, withoutDue])).toEqual([withDue]);
  });
});
