import { useState } from "react";
import { ApiError } from "../api/client";
import { linkTaskToGoal, unlinkTaskFromGoal } from "../api/goals";
import { CalendarTaskPanel } from "../components/calendar/CalendarTaskPanel";
import { CalendarToolbar } from "../components/calendar/CalendarToolbar";
import { DayCalendar } from "../components/calendar/DayCalendar";
import { MonthCalendar } from "../components/calendar/MonthCalendar";
import { WeekCalendar } from "../components/calendar/WeekCalendar";
import { ErrorMessage } from "../components/ErrorMessage";
import { LoadingState } from "../components/LoadingState";
import {
  getInitialViewMode,
  navigatePeriod,
  parseDateKey,
  type CalendarViewMode,
} from "../domain/calendar";
import type { Priority, Task } from "../domain/types";
import { useGoals } from "../hooks/useGoals";
import { useCalendarTasks } from "../hooks/useCalendarTasks";
import { useCompleteTask, useCreateTask, useUpdateTask } from "../hooks/useTasks";

async function syncTaskGoal(
  taskId: string,
  previousGoalId: string | null | undefined,
  newGoalId: string | null,
) {
  if ((previousGoalId ?? null) === newGoalId) return;
  if (newGoalId) {
    await linkTaskToGoal(taskId, newGoalId);
  } else {
    await unlinkTaskFromGoal(taskId);
  }
}

export function CalendarPage() {
  const [viewMode, setViewMode] = useState<CalendarViewMode>(getInitialViewMode);
  const [anchorDate, setAnchorDate] = useState(() => new Date());
  const [panelMode, setPanelMode] = useState<"create" | "edit" | null>(null);
  const [selectedDate, setSelectedDate] = useState<string | null>(null);
  const [selectedTask, setSelectedTask] = useState<Task | null>(null);
  const [formError, setFormError] = useState<string | null>(null);
  const [isSaving, setIsSaving] = useState(false);

  const { data, isLoading, isError, error } = useCalendarTasks(viewMode, anchorDate);
  const { data: goalsData } = useGoals();
  const createMutation = useCreateTask();
  const updateMutation = useUpdateTask();
  const completeMutation = useCompleteTask();

  const goals = goalsData?.items ?? [];
  const tasksByDate = data?.byDate ?? new Map<string, Task[]>();

  const listError =
    isError && error instanceof ApiError
      ? error.message
      : isError
        ? "Não foi possível carregar o calendário."
        : null;

  function openCreatePanel(dateKey: string) {
    setPanelMode("create");
    setSelectedDate(dateKey);
    setSelectedTask(null);
    setFormError(null);
  }

  function openEditPanel(task: Task) {
    setPanelMode("edit");
    setSelectedTask(task);
    setSelectedDate(task.due_date ?? null);
    setFormError(null);
  }

  function closePanel() {
    setPanelMode(null);
    setSelectedDate(null);
    setSelectedTask(null);
    setFormError(null);
  }

  async function handleCreate(input: {
    title: string;
    description: string;
    priority: Priority;
    due_date?: string | null;
    goal_id?: string | null;
  }) {
    setIsSaving(true);
    setFormError(null);
    try {
      await createMutation.mutateAsync({
        title: input.title,
        description: input.description || null,
        priority: input.priority,
        due_date: input.due_date ?? selectedDate,
        goal_id: input.goal_id,
      });
      closePanel();
    } catch (err) {
      setFormError(err instanceof ApiError ? err.message : "Não foi possível criar a tarefa.");
    } finally {
      setIsSaving(false);
    }
  }

  async function handleUpdate(input: {
    title: string;
    description: string;
    priority: Priority;
    due_date: string | null;
    goal_id: string | null;
  }) {
    if (!selectedTask) return;
    setIsSaving(true);
    setFormError(null);
    try {
      await updateMutation.mutateAsync({
        taskId: selectedTask.id,
        input: {
          title: input.title,
          description: input.description || null,
          priority: input.priority,
          due_date: input.due_date,
        },
      });
      await syncTaskGoal(selectedTask.id, selectedTask.goal_id, input.goal_id);
      closePanel();
    } catch (err) {
      setFormError(err instanceof ApiError ? err.message : "Não foi possível salvar a tarefa.");
    } finally {
      setIsSaving(false);
    }
  }

  async function handleComplete(taskId: string) {
    setIsSaving(true);
    setFormError(null);
    try {
      await completeMutation.mutateAsync(taskId);
      closePanel();
    } catch (err) {
      setFormError(err instanceof ApiError ? err.message : "Não foi possível concluir a tarefa.");
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <section className="calendar-page" data-testid="calendar-page">
      <h2>Calendário</h2>
      <p className="calendar-hint">Apenas tarefas com data de vencimento aparecem no calendário.</p>

      <CalendarToolbar
        viewMode={viewMode}
        anchorDate={anchorDate}
        onViewModeChange={setViewMode}
        onNavigate={(direction) => setAnchorDate(navigatePeriod(viewMode, anchorDate, direction))}
        onToday={() => setAnchorDate(new Date())}
      />

      {isLoading && <LoadingState message="Carregando calendário…" />}
      {listError && <ErrorMessage message={listError} />}

      {!isLoading && !listError && (
        <>
          {viewMode === "month" && (
            <MonthCalendar
              anchorDate={anchorDate}
              tasksByDate={tasksByDate}
              onDayClick={openCreatePanel}
              onTaskClick={openEditPanel}
            />
          )}
          {viewMode === "week" && (
            <WeekCalendar
              anchorDate={anchorDate}
              tasksByDate={tasksByDate}
              onDayClick={(dateKey) => {
                setAnchorDate(parseDateKey(dateKey));
                setViewMode("day");
              }}
              onTaskClick={openEditPanel}
            />
          )}
          {viewMode === "day" && (
            <DayCalendar
              anchorDate={anchorDate}
              tasksByDate={tasksByDate}
              onDayClick={openCreatePanel}
              onTaskClick={openEditPanel}
            />
          )}
        </>
      )}

      <CalendarTaskPanel
        mode={panelMode}
        selectedDate={selectedDate}
        selectedTask={selectedTask}
        goals={goals}
        onCreate={handleCreate}
        onUpdate={handleUpdate}
        onComplete={handleComplete}
        onClose={closePanel}
        isSubmitting={isSaving}
        serverError={formError}
      />
    </section>
  );
}
