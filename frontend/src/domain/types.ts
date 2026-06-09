export type Priority = "low" | "medium" | "high";

export type TaskStatus = "pending" | "completed";

export interface SubtaskSummary {
  total: number;
  completed: number;
}

export interface Tag {
  id: string;
  name: string;
  created_at: string;
}

export interface TagCreate {
  name: string;
}

export interface TagListResponse {
  items: Tag[];
}

export interface Subtask {
  id: string;
  parent_task_id: string;
  title: string;
  status: TaskStatus;
  created_at: string;
  updated_at: string;
  completed_at?: string | null;
}

export interface SubtaskCreate {
  title: string;
}

export interface SubtaskUpdate {
  title?: string;
  status?: TaskStatus;
}

export interface SubtaskListResponse {
  items: Subtask[];
}

export interface TaskFilters {
  priority?: Priority[];
  due_before?: string | null;
  due_after?: string | null;
  tag_id?: string[];
  goal_id?: string | null;
  limit?: number;
}

export interface Task {
  id: string;
  title: string;
  description?: string | null;
  priority: Priority;
  due_date?: string | null;
  status: TaskStatus;
  goal_id?: string | null;
  tags?: Tag[];
  subtask_summary?: SubtaskSummary;
  created_at: string;
  updated_at: string;
  completed_at?: string | null;
}

export interface TaskCreate {
  title: string;
  description?: string | null;
  priority: Priority;
  due_date?: string | null;
  goal_id?: string | null;
}

export interface TaskUpdate {
  title: string;
  description?: string | null;
  priority: Priority;
  due_date?: string | null;
}

export interface Goal {
  id: string;
  title: string;
  description?: string | null;
  task_count: number;
  created_at: string;
  updated_at: string;
}

export interface GoalDetail extends Goal {
  tasks?: Task[];
}

export interface GoalCreate {
  title: string;
  description?: string | null;
}

export interface GoalUpdate {
  title?: string;
  description?: string | null;
}

export interface GoalListResponse {
  items: Goal[];
}

export interface GoalTaskListResponse {
  items: Task[];
}

export interface TaskListResponse {
  items: Task[];
  next_cursor?: string | null;
}

export interface ValidationErrorItem {
  loc: (string | number)[];
  msg: string;
  type: string;
}

export interface ValidationErrorBody {
  detail: ValidationErrorItem[];
}
