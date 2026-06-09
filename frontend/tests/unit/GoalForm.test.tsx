import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { GoalForm } from "../../src/components/GoalForm";

describe("GoalForm", () => {
  it("exibe erro quando título está vazio", () => {
    const onSubmit = vi.fn();

    render(<GoalForm onSubmit={onSubmit} />);

    fireEvent.click(screen.getByRole("button", { name: /adicionar meta/i }));

    expect(screen.getByRole("alert")).toHaveTextContent("Título é obrigatório");
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it("envia meta com título válido", () => {
    const onSubmit = vi.fn();

    render(<GoalForm onSubmit={onSubmit} />);

    fireEvent.change(screen.getByLabelText(/título/i), {
      target: { value: "  Aprender React  " },
    });
    fireEvent.change(screen.getByLabelText(/descrição/i), {
      target: { value: "Curso completo" },
    });
    fireEvent.click(screen.getByRole("button", { name: /adicionar meta/i }));

    expect(onSubmit).toHaveBeenCalledWith({
      title: "Aprender React",
      description: "Curso completo",
    });
  });
});
