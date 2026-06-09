import type { CalendarViewMode } from "../../domain/calendar";
import { formatPeriodLabel } from "../../domain/calendar";

const VIEW_MODES: { id: CalendarViewMode; label: string }[] = [
  { id: "day", label: "Dia" },
  { id: "week", label: "Semana" },
  { id: "month", label: "Mês" },
];

export interface CalendarToolbarProps {
  viewMode: CalendarViewMode;
  anchorDate: Date;
  onViewModeChange: (mode: CalendarViewMode) => void;
  onNavigate: (direction: -1 | 1) => void;
  onToday: () => void;
}

export function CalendarToolbar({
  viewMode,
  anchorDate,
  onViewModeChange,
  onNavigate,
  onToday,
}: CalendarToolbarProps) {
  const periodLabel = formatPeriodLabel(viewMode, anchorDate);

  return (
    <div className="calendar-toolbar" data-testid="calendar-toolbar">
      <div className="calendar-toolbar-nav">
        <button
          type="button"
          className="btn-icon"
          aria-label="Período anterior"
          onClick={() => onNavigate(-1)}
        >
          ◀
        </button>
        <h3 className="calendar-period-label" aria-live="polite">
          {periodLabel}
        </h3>
        <button
          type="button"
          className="btn-icon"
          aria-label="Próximo período"
          onClick={() => onNavigate(1)}
        >
          ▶
        </button>
      </div>

      <div className="calendar-toolbar-actions">
        <button type="button" className="btn-secondary btn-today" onClick={onToday}>
          Hoje
        </button>
        <div className="calendar-view-toggle" role="group" aria-label="Modo de visualização">
          {VIEW_MODES.map((mode) => (
            <button
              key={mode.id}
              type="button"
              className={viewMode === mode.id ? "view-toggle-btn active" : "view-toggle-btn"}
              aria-pressed={viewMode === mode.id}
              onClick={() => onViewModeChange(mode.id)}
            >
              {mode.label}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}
