import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { TaskFilters } from "../../src/components/TaskFilters";
import type { Tag } from "../../src/domain/types";

const tags: Tag[] = [
  { id: "tag-1", name: "estudos", created_at: "2026-06-01T00:00:00Z" },
];

describe("TaskFilters", () => {
  it("chama onChange ao selecionar prioridade", () => {
    const onChange = vi.fn();

    render(
      <TaskFilters filters={{}} tags={tags} goals={[]} onChange={onChange} onClear={vi.fn()} />,
    );

    const altaCheckbox = screen.getByRole("checkbox", { name: /alta/i });
    fireEvent.click(altaCheckbox);

    expect(onChange).toHaveBeenCalledWith({ priority: ["high"] });
  });

  it("exibe botão limpar quando há filtros ativos", () => {
    render(
      <TaskFilters
        filters={{ priority: ["high"] }}
        tags={tags}
        goals={[]}
        onChange={vi.fn()}
        onClear={vi.fn()}
      />,
    );

    expect(screen.getByRole("button", { name: /limpar filtros/i })).toBeInTheDocument();
  });
});
