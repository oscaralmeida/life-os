import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { TaskEditForm } from "../../src/components/TaskEditForm";
import type { Task } from "../../src/domain/types";

const sampleTask: Task = {
  id: "task-1",
  title: "Tarefa existente",
  description: "Detalhes",
  priority: "medium",
  due_date: "2026-06-15",
  status: "pending",
  created_at: "2026-06-01T10:00:00Z",
  updated_at: "2026-06-01T10:00:00Z",
};

describe("TaskEditForm", () => {
  it("exibe erro quando título está vazio", () => {
    const onSubmit = vi.fn();
    const onCancel = vi.fn();

    render(<TaskEditForm task={sampleTask} onSubmit={onSubmit} onCancel={onCancel} />);

    fireEvent.change(screen.getByLabelText(/título/i), { target: { value: "   " } });
    fireEvent.click(screen.getByRole("button", { name: /salvar alterações/i }));

    expect(screen.getByRole("alert")).toHaveTextContent("Título é obrigatório");
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it("envia alterações com vencimento atualizado", () => {
    const onSubmit = vi.fn();
    const onCancel = vi.fn();

    render(<TaskEditForm task={sampleTask} onSubmit={onSubmit} onCancel={onCancel} />);

    fireEvent.change(screen.getByLabelText(/título/i), { target: { value: "Título atualizado" } });
    fireEvent.change(screen.getByLabelText(/prioridade/i), { target: { value: "high" } });
    fireEvent.change(screen.getByLabelText(/vencimento/i), { target: { value: "2026-07-01" } });
    fireEvent.click(screen.getByRole("button", { name: /salvar alterações/i }));

    expect(onSubmit).toHaveBeenCalledWith({
      title: "Título atualizado",
      description: "Detalhes",
      priority: "high",
      due_date: "2026-07-01",
      goal_id: null,
    });
  });

  it("envia due_date null ao limpar vencimento", () => {
    const onSubmit = vi.fn();
    const onCancel = vi.fn();

    render(<TaskEditForm task={sampleTask} onSubmit={onSubmit} onCancel={onCancel} />);

    fireEvent.change(screen.getByLabelText(/vencimento/i), { target: { value: "" } });
    fireEvent.click(screen.getByRole("button", { name: /salvar alterações/i }));

    expect(onSubmit).toHaveBeenCalledWith({
      title: "Tarefa existente",
      description: "Detalhes",
      priority: "medium",
      due_date: null,
      goal_id: null,
    });
  });

  it("chama onCancel ao clicar em cancelar", () => {
    const onSubmit = vi.fn();
    const onCancel = vi.fn();

    render(<TaskEditForm task={sampleTask} onSubmit={onSubmit} onCancel={onCancel} />);

    fireEvent.click(screen.getByRole("button", { name: /cancelar/i }));

    expect(onCancel).toHaveBeenCalled();
    expect(onSubmit).not.toHaveBeenCalled();
  });
});
