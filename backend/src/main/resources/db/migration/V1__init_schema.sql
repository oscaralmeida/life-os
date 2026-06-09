-- LifeOS initial schema (PostgreSQL 16+)
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE goals (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE tasks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    priority        VARCHAR(10) NOT NULL,
    due_date        DATE,
    status          VARCHAR(10) NOT NULL,
    goal_id         UUID REFERENCES goals (id) ON DELETE SET NULL,
    parent_task_id  UUID REFERENCES tasks (id) ON DELETE CASCADE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at    TIMESTAMPTZ,
    CONSTRAINT chk_tasks_priority CHECK (priority IN ('low', 'medium', 'high')),
    CONSTRAINT chk_tasks_status CHECK (status IN ('pending', 'completed'))
);

CREATE TABLE subtasks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parent_task_id  UUID NOT NULL REFERENCES tasks (id) ON DELETE CASCADE,
    title           VARCHAR(200) NOT NULL,
    status          VARCHAR(10) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at    TIMESTAMPTZ,
    CONSTRAINT chk_subtasks_status CHECK (status IN ('pending', 'completed'))
);

CREATE TABLE tags (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(50) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE task_tags (
    task_id UUID NOT NULL REFERENCES tasks (id) ON DELETE CASCADE,
    tag_id  UUID NOT NULL REFERENCES tags (id) ON DELETE CASCADE,
    PRIMARY KEY (task_id, tag_id)
);

CREATE INDEX idx_tasks_pending_list
    ON tasks (status, priority DESC, due_date ASC NULLS LAST, created_at ASC, id ASC)
    WHERE parent_task_id IS NULL;

CREATE INDEX idx_tasks_goal_id ON tasks (goal_id) WHERE goal_id IS NOT NULL;
CREATE INDEX idx_subtasks_parent ON subtasks (parent_task_id);
CREATE INDEX idx_task_tags_tag ON task_tags (tag_id);
CREATE UNIQUE INDEX idx_tags_name_lower ON tags (LOWER(name));
