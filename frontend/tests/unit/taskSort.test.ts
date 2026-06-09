import { describe, expect, it } from "vitest";
import { sortTasks, taskSort } from "../../src/domain/taskSort";
import type { Task } from "../../src/domain/types";

const NOW = "2026-06-01T00:00:00Z";

function task(
  id: string,
  priority: Task["priority"],
  dueDate: string | null,
  createdAt: string,
): Task {
  return {
    id,
    title: `Tarefa ${id}`,
    priority,
    due_date: dueDate,
    status: "pending",
    created_at: createdAt,
    updated_at: NOW,
  };
}

function id(suffix: string): string {
  return `00000000-0000-4000-8000-${suffix.padStart(12, "0")}`;
}

describe("taskSort", () => {
  it("ordena T1–T5 conforme spec", () => {
    const t1 = task(id("2"), "high", "2026-06-10", "2026-06-01T10:00:00Z");
    const t2 = task(id("1"), "high", "2026-06-10", "2026-06-02T10:00:00Z");
    const t3 = task(id("3"), "high", null, "2026-06-01T11:00:00Z");
    const t4 = task(id("4"), "high", null, "2026-06-01T12:00:00Z");
    const t5 = task(id("5"), "medium", "2026-06-05", "2026-06-03T10:00:00Z");

    expect(sortTasks([t5, t3, t1, t4, t2])).toEqual([t1, t2, t3, t4, t5]);
  });

  it("ordena X–Y–Z conforme spec", () => {
    const x = task(id("10"), "high", null, "2026-06-01T08:00:00Z");
    const y = task(id("8"), "high", null, "2026-06-03T08:00:00Z");
    const z = task(id("12"), "high", null, "2026-06-03T08:00:00Z");

    expect(sortTasks([z, y, x])).toEqual([x, y, z]);
  });

  it("compare é anti-simétrico", () => {
    const a = task(id("100"), "low", null, "2026-06-01T10:00:00Z");
    const b = task(id("200"), "high", "2026-06-01", "2026-06-02T10:00:00Z");
    expect(taskSort(a, b)).toBeGreaterThan(0);
    expect(taskSort(b, a)).toBeLessThan(0);
    expect(taskSort(a, a)).toBe(0);
  });
});
