import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { CalendarToolbar } from "../../src/components/calendar/CalendarToolbar";

const ANCHOR = new Date(2026, 5, 15);

describe("CalendarToolbar", () => {
  it("exibe label do período e botões de navegação", () => {
    render(
      <CalendarToolbar
        viewMode="month"
        anchorDate={ANCHOR}
        onViewModeChange={vi.fn()}
        onNavigate={vi.fn()}
        onToday={vi.fn()}
      />,
    );

    expect(screen.getByRole("heading", { level: 3 })).toHaveTextContent(/junho de 2026/i);
    expect(screen.getByRole("button", { name: /período anterior/i })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /próximo período/i })).toBeInTheDocument();
  });

  it("troca modo de visualização", () => {
    const onViewModeChange = vi.fn();
    render(
      <CalendarToolbar
        viewMode="month"
        anchorDate={ANCHOR}
        onViewModeChange={onViewModeChange}
        onNavigate={vi.fn()}
        onToday={vi.fn()}
      />,
    );

    fireEvent.click(screen.getByRole("button", { name: "Semana" }));
    expect(onViewModeChange).toHaveBeenCalledWith("week");
  });

  it("aciona Hoje e navegação", () => {
    const onToday = vi.fn();
    const onNavigate = vi.fn();
    render(
      <CalendarToolbar
        viewMode="month"
        anchorDate={ANCHOR}
        onViewModeChange={vi.fn()}
        onNavigate={onNavigate}
        onToday={onToday}
      />,
    );

    fireEvent.click(screen.getByRole("button", { name: "Hoje" }));
    fireEvent.click(screen.getByRole("button", { name: /próximo período/i }));

    expect(onToday).toHaveBeenCalled();
    expect(onNavigate).toHaveBeenCalledWith(1);
  });
});
