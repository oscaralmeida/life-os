import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { TaskList } from "../../src/components/TaskList";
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

describe("TaskList", () => {
  it("renderiza tarefas na ordem do taskSort", () => {
    const t1 = task(id("2"), "high", "2026-06-10", "2026-06-01T10:00:00Z");
    const t2 = task(id("1"), "high", "2026-06-10", "2026-06-02T10:00:00Z");
    const t5 = task(id("5"), "medium", "2026-06-05", "2026-06-03T10:00:00Z");

    render(<TaskList tasks={[t5, t1, t2]} onComplete={vi.fn()} />);

    const titles = screen.getAllByText(/Tarefa /).map((el) => el.textContent);
    expect(titles).toEqual(["Tarefa " + id("2"), "Tarefa " + id("1"), "Tarefa " + id("5")]);
  });

  it("exibe mensagem quando lista está vazia", () => {
    render(<TaskList tasks={[]} onComplete={vi.fn()} />);
    expect(screen.getByText(/nenhuma tarefa pendente/i)).toBeInTheDocument();
  });
});
