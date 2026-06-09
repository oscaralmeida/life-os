import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { TaskForm } from "../../src/components/TaskForm";

describe("TaskForm", () => {
  it("exibe erro quando título está vazio", () => {
    const onSubmit = vi.fn();

    render(<TaskForm onSubmit={onSubmit} />);

    fireEvent.click(screen.getByRole("button", { name: /adicionar tarefa/i }));

    expect(screen.getByRole("alert")).toHaveTextContent("Título é obrigatório");
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it("envia tarefa com título válido", () => {
    const onSubmit = vi.fn();

    render(<TaskForm onSubmit={onSubmit} />);

    fireEvent.change(screen.getByLabelText(/título/i), {
      target: { value: "  Estudar Java  " },
    });
    fireEvent.change(screen.getByLabelText(/prioridade/i), {
      target: { value: "high" },
    });
    fireEvent.click(screen.getByRole("button", { name: /adicionar tarefa/i }));

    expect(onSubmit).toHaveBeenCalledWith({
      title: "Estudar Java",
      description: "",
      priority: "high",
      due_date: null,
      goal_id: null,
    });
  });

  it("envia tarefa com data de vencimento", () => {
    const onSubmit = vi.fn();

    render(<TaskForm onSubmit={onSubmit} />);

    fireEvent.change(screen.getByLabelText(/título/i), {
      target: { value: "Tarefa com prazo" },
    });
    fireEvent.change(screen.getByLabelText(/vencimento/i), {
      target: { value: "2026-06-15" },
    });
    fireEvent.click(screen.getByRole("button", { name: /adicionar tarefa/i }));

    expect(onSubmit).toHaveBeenCalledWith({
      title: "Tarefa com prazo",
      description: "",
      priority: "medium",
      due_date: "2026-06-15",
      goal_id: null,
    });
  });
});
