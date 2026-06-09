import type { ReactElement } from "react";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { CalendarPage } from "../../src/pages/CalendarPage";
import type { Task } from "../../src/domain/types";

const TASK: Task = {
  id: "00000000-0000-4000-8000-000000000077",
  title: "Tarefa do dia",
  priority: "high",
  due_date: "2026-06-10",
  status: "pending",
  created_at: "2026-06-01T10:00:00Z",
  updated_at: "2026-06-01T10:00:00Z",
};

vi.mock("../../src/hooks/useCalendarTasks", () => ({
  useCalendarTasks: vi.fn(),
  CALENDAR_TASKS_KEY: "calendar-tasks",
}));

vi.mock("../../src/hooks/useGoals", () => ({
  useGoals: () => ({ data: { items: [] } }),
}));

vi.mock("../../src/hooks/useTasks", () => ({
  useCreateTask: () => ({ mutateAsync: vi.fn() }),
  useUpdateTask: () => ({ mutateAsync: vi.fn() }),
  useCompleteTask: () => ({ mutateAsync: vi.fn() }),
}));

import { useCalendarTasks } from "../../src/hooks/useCalendarTasks";

function renderWithProviders(ui: ReactElement) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={client}>{ui}</QueryClientProvider>);
}

describe("CalendarPage", () => {
  beforeEach(() => {
    vi.mocked(useCalendarTasks).mockReturnValue({
      data: {
        items: [TASK],
        byDate: new Map([["2026-06-10", [TASK]]]),
        range: { start: "2026-06-01", end: "2026-06-30" },
      },
      isLoading: false,
      isError: false,
      error: null,
    } as ReturnType<typeof useCalendarTasks>);
  });

  it("renderiza calendário mensal com tarefa", () => {
    renderWithProviders(<CalendarPage />);
    expect(screen.getByRole("heading", { name: "Calendário" })).toBeInTheDocument();
    expect(screen.getByTestId("month-calendar")).toBeInTheDocument();
    expect(screen.getByText("Tarefa do dia")).toBeInTheDocument();
  });

  it("abre painel ao clicar em chip de tarefa", async () => {
    renderWithProviders(<CalendarPage />);
    fireEvent.click(screen.getByRole("button", { name: /tarefa do dia/i }));

    await waitFor(() => {
      expect(screen.getByTestId("calendar-task-panel")).toBeInTheDocument();
      expect(screen.getByRole("heading", { name: /editar tarefa/i })).toBeInTheDocument();
    });
  });
});
