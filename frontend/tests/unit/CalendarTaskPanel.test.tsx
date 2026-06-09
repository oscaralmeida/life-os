import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { CalendarTaskPanel } from "../../src/components/calendar/CalendarTaskPanel";
import type { Task } from "../../src/domain/types";

const TASK: Task = {
  id: "00000000-0000-4000-8000-000000000050",
  title: "Editar no calendário",
  priority: "medium",
  due_date: "2026-06-10",
  status: "pending",
  created_at: "2026-06-01T10:00:00Z",
  updated_at: "2026-06-01T10:00:00Z",
};

describe("CalendarTaskPanel", () => {
  it("pré-preenche due_date no modo criar", () => {
    render(
      <CalendarTaskPanel
        mode="create"
        selectedDate="2026-06-15"
        selectedTask={null}
        onCreate={vi.fn()}
        onUpdate={vi.fn()}
        onClose={vi.fn()}
      />,
    );

    expect(screen.getByLabelText(/vencimento/i)).toHaveValue("2026-06-15");
    expect(screen.getByRole("heading", { name: /nova tarefa/i })).toBeInTheDocument();
  });

  it("exibe formulário de edição no modo edit", () => {
    render(
      <CalendarTaskPanel
        mode="edit"
        selectedDate="2026-06-10"
        selectedTask={TASK}
        onCreate={vi.fn()}
        onUpdate={vi.fn()}
        onComplete={vi.fn()}
        onClose={vi.fn()}
      />,
    );

    expect(screen.getByRole("heading", { name: /editar tarefa/i })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /concluir tarefa/i })).toBeInTheDocument();
  });

  it("não renderiza quando mode é null", () => {
    const { container } = render(
      <CalendarTaskPanel
        mode={null}
        selectedDate={null}
        selectedTask={null}
        onCreate={vi.fn()}
        onUpdate={vi.fn()}
        onClose={vi.fn()}
      />,
    );
    expect(container).toBeEmptyDOMElement();
  });
});
