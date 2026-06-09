import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { CalendarTaskChip } from "../../src/components/calendar/CalendarTaskChip";
import type { Task } from "../../src/domain/types";

const BASE: Task = {
  id: "00000000-0000-4000-8000-000000000099",
  title: "Revisar relatório",
  priority: "high",
  due_date: "2026-06-10",
  status: "pending",
  created_at: "2026-06-01T10:00:00Z",
  updated_at: "2026-06-01T10:00:00Z",
};

describe("CalendarTaskChip", () => {
  it("renderiza tarefa pendente com classe de prioridade", () => {
    render(<CalendarTaskChip task={BASE} onClick={vi.fn()} />);
    const chip = screen.getByRole("button", { name: /pendente/i });
    expect(chip).toHaveClass("priority-high");
    expect(chip).not.toHaveClass("calendar-task-chip--completed");
  });

  it("renderiza tarefa concluída com estilo atenuado", () => {
    render(
      <CalendarTaskChip task={{ ...BASE, status: "completed" }} onClick={vi.fn()} />,
    );
    const chip = screen.getByRole("button", { name: /concluída/i });
    expect(chip).toHaveClass("calendar-task-chip--completed");
  });

  it("dispara onClick ao clicar", () => {
    const onClick = vi.fn();
    render(<CalendarTaskChip task={BASE} onClick={onClick} />);
    fireEvent.click(screen.getByRole("button", { name: /revisar relatório/i }));
    expect(onClick).toHaveBeenCalledWith(BASE);
  });
});
