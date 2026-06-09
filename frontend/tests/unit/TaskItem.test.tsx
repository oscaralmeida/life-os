import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { TaskItem } from "../../src/components/TaskItem";
import type { Task } from "../../src/domain/types";

const taskWithTags: Task = {
  id: "task-1",
  title: "Tarefa etiquetada",
  description: null,
  priority: "medium",
  due_date: "2026-06-10",
  status: "pending",
  tags: [
    { id: "tag-1", name: "estudo", created_at: "2026-06-01T00:00:00Z" },
    { id: "tag-2", name: "urgente", created_at: "2026-06-01T00:00:00Z" },
  ],
  subtask_summary: { total: 2, completed: 1 },
  created_at: "2026-06-01T10:00:00Z",
  updated_at: "2026-06-01T10:00:00Z",
};

describe("TaskItem", () => {
  it("exibe chips de etiquetas", () => {
    render(<TaskItem task={taskWithTags} />);

    expect(screen.getByText("estudo")).toBeInTheDocument();
    expect(screen.getByText("urgente")).toBeInTheDocument();
  });

  it("exibe vencimento e resumo de subtarefas", () => {
    render(<TaskItem task={taskWithTags} />);

    expect(screen.getByText(/vence em 10\/06\/2026/i)).toBeInTheDocument();
    expect(screen.getByText(/subtarefas: 1\/2/i)).toBeInTheDocument();
  });
});
