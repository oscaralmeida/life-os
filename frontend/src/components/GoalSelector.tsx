import type { Goal } from "../domain/types";

export interface GoalSelectorProps {
  goals: Goal[];
  value: string;
  onChange: (goalId: string) => void;
  id?: string;
}

export function GoalSelector({ goals, value, onChange, id = "goal-label" }: GoalSelectorProps) {
  return (
    <label className="field">
      <span id={id}>Meta</span>
      <select
        name="goal_id"
        aria-labelledby={id}
        value={value}
        onChange={(e) => onChange(e.target.value)}
      >
        <option value="">Nenhuma</option>
        {goals.map((goal) => (
          <option key={goal.id} value={goal.id}>
            {goal.title}
          </option>
        ))}
      </select>
    </label>
  );
}
