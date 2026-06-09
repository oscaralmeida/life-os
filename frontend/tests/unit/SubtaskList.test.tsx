import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { SubtaskList } from "../../src/components/SubtaskList";
import type { Subtask } from "../../src/domain/types";

const subtasks: Subtask[] = [
  {
    id: "sub-1",
    parent_task_id: "task-1",
    title: "Passo 1",
    status: "pending",
    created_at: "2026-06-01T00:00:00Z",
    updated_at: "2026-06-01T00:00:00Z",
  },
];

describe("SubtaskList", () => {
  it("renderiza subtarefas e permite adicionar", () => {
    const onAdd = vi.fn();

    render(
      <SubtaskList
        subtasks={subtasks}
        onAdd={onAdd}
        onToggleComplete={vi.fn()}
        onDelete={vi.fn()}
      />,
    );

    expect(screen.getByText("Passo 1")).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText(/título da subtarefa/i), {
      target: { value: "Passo 2" },
    });
    fireEvent.click(screen.getByRole("button", { name: /adicionar/i }));

    expect(onAdd).toHaveBeenCalledWith("Passo 2");
  });

  it("chama onToggleComplete ao marcar checkbox", () => {
    const onToggle = vi.fn();

    render(
      <SubtaskList
        subtasks={subtasks}
        onAdd={vi.fn()}
        onToggleComplete={onToggle}
        onDelete={vi.fn()}
      />,
    );

    fireEvent.click(screen.getByLabelText(/concluir subtarefa/i));
    expect(onToggle).toHaveBeenCalledWith(subtasks[0]);
  });
});
