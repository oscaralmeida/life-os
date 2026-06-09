import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { TagSelector } from "../../src/components/TagSelector";
import type { Tag } from "../../src/domain/types";

const tags: Tag[] = [
  { id: "tag-1", name: "estudo", created_at: "2026-06-01T00:00:00Z" },
  { id: "tag-2", name: "trabalho", created_at: "2026-06-01T00:00:00Z" },
];

describe("TagSelector", () => {
  it("seleciona etiqueta ao marcar checkbox", () => {
    const onChange = vi.fn();

    render(<TagSelector tags={tags} selectedIds={[]} onChange={onChange} />);

    fireEvent.click(screen.getByRole("checkbox", { name: /estudo/i }));
    expect(onChange).toHaveBeenCalledWith(["tag-1"]);
  });

  it("desmarca etiqueta selecionada", () => {
    const onChange = vi.fn();

    render(<TagSelector tags={tags} selectedIds={["tag-1"]} onChange={onChange} />);

    fireEvent.click(screen.getByRole("checkbox", { name: /estudo/i }));
    expect(onChange).toHaveBeenCalledWith([]);
  });

  it("cria nova etiqueta via formulário", () => {
    const onCreateTag = vi.fn();

    render(
      <TagSelector
        tags={[]}
        selectedIds={[]}
        onChange={vi.fn()}
        onCreateTag={onCreateTag}
      />,
    );

    fireEvent.change(screen.getByLabelText(/nome da nova etiqueta/i), {
      target: { value: "urgente" },
    });
    fireEvent.click(screen.getByRole("button", { name: /^adicionar$/i }));

    expect(onCreateTag).toHaveBeenCalledWith("urgente");
  });
});
