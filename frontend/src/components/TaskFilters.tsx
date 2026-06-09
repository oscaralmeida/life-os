import type { Goal, Priority, Tag, TaskFilters as TaskFiltersType } from "../domain/types";

const PRIORITY_OPTIONS: { value: Priority; label: string }[] = [
  { value: "high", label: "Alta" },
  { value: "medium", label: "Média" },
  { value: "low", label: "Baixa" },
];

export interface TaskFiltersProps {
  filters: TaskFiltersType;
  tags: Tag[];
  goals: Goal[];
  onChange: (filters: TaskFiltersType) => void;
  onClear: () => void;
}

export function TaskFilters({ filters, tags, goals, onChange, onClear }: TaskFiltersProps) {
  const selectedPriorities = filters.priority ?? [];
  const selectedTagIds = filters.tag_id ?? [];

  function togglePriority(priority: Priority) {
    const next = selectedPriorities.includes(priority)
      ? selectedPriorities.filter((p) => p !== priority)
      : [...selectedPriorities, priority];
    onChange({ ...filters, priority: next.length > 0 ? next : undefined });
  }

  function toggleTag(tagId: string) {
    const next = selectedTagIds.includes(tagId)
      ? selectedTagIds.filter((id) => id !== tagId)
      : [...selectedTagIds, tagId];
    onChange({ ...filters, tag_id: next.length > 0 ? next : undefined });
  }

  const hasFilters =
    (filters.priority?.length ?? 0) > 0 ||
    !!filters.due_before ||
    !!filters.due_after ||
    (filters.tag_id?.length ?? 0) > 0 ||
    !!filters.goal_id;

  return (
    <section className="task-filters" aria-label="Filtros de tarefas">
      <h3 className="task-filters-title">Filtros</h3>

      <fieldset className="task-filters-group">
        <legend>Prioridade</legend>
        {PRIORITY_OPTIONS.map((opt) => (
          <label key={opt.value} className="filter-chip">
            <input
              type="checkbox"
              checked={selectedPriorities.includes(opt.value)}
              onChange={() => togglePriority(opt.value)}
            />
            {opt.label}
          </label>
        ))}
      </fieldset>

      <div className="task-filters-group task-filters-dates">
        <label>
          Vence até
          <input
            type="date"
            value={filters.due_before ?? ""}
            onChange={(e) =>
              onChange({ ...filters, due_before: e.target.value || undefined })
            }
          />
        </label>
        <label>
          Vence a partir de
          <input
            type="date"
            value={filters.due_after ?? ""}
            onChange={(e) =>
              onChange({ ...filters, due_after: e.target.value || undefined })
            }
          />
        </label>
      </div>

      {tags.length > 0 && (
        <fieldset className="task-filters-group">
          <legend>Etiquetas</legend>
          {tags.map((tag) => (
            <label key={tag.id} className="filter-chip">
              <input
                type="checkbox"
                checked={selectedTagIds.includes(tag.id)}
                onChange={() => toggleTag(tag.id)}
              />
              {tag.name}
            </label>
          ))}
        </fieldset>
      )}

      {goals.length > 0 && (
        <div className="task-filters-group">
          <label>
            Meta
            <select
              value={filters.goal_id ?? ""}
              onChange={(e) =>
                onChange({ ...filters, goal_id: e.target.value || undefined })
              }
            >
              <option value="">Todas</option>
              {goals.map((goal) => (
                <option key={goal.id} value={goal.id}>
                  {goal.title}
                </option>
              ))}
            </select>
          </label>
        </div>
      )}

      {hasFilters && (
        <button type="button" className="btn-link" onClick={onClear}>
          Limpar filtros
        </button>
      )}
    </section>
  );
}
