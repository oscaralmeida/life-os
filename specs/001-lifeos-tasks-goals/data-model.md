# Data Model: LifeOS — Gerenciamento de Tarefas e Metas

**Date**: 2026-06-02 | **Spec**: [spec.md](./spec.md) | **Plan**: [plan.md](./plan.md)

**Persistência**: PostgreSQL 16+ em todos os ambientes | **Migrações**: Flyway

## Entity-Relationship Diagram

```text
┌─────────────┐       0..1      ┌─────────────┐
│    Goal     │◄────────────────│    Task     │
│             │    goal_id      │  (top-level)│
└─────────────┘                 └──────┬──────┘
                                       │ 1
                                       │
                                       │ *
                                 ┌─────▼──────┐
                                 │  Subtask   │
                                 │ (1 level)  │
                                 └────────────┘

┌─────────────┐    *    ┌─────────────┐    *    ┌─────────────┐
│    Tag      │◄───────►│  task_tags  │◄───────►│    Task     │
└─────────────┘         └─────────────┘         └─────────────┘
```

**Regras relacionais**:
- Task (top-level) → Goal: N:1 opcional; cada tarefa referencia no máximo uma meta (FR-008).
- Task → Subtask: 1:N; subtarefa MUST ter `parent_task_id`; sem aninhamento além de um nível.
- Task ↔ Tag: N:M via `task_tags`.
- Subtarefas MUST NOT aparecer na listagem padrão de tarefas de topo (FR-012).

---

## Goal (Meta)

Objetivo de longo prazo que agrupa zero ou mais tarefas.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `id` | UUID | sim (auto) | Identificador interno único |
| `title` | string(200) | sim | Nome/título da meta |
| `description` | text | não | Descrição opcional |
| `created_at` | datetime (UTC) | sim (auto) | Data de criação |
| `updated_at` | datetime (UTC) | sim (auto) | Última atualização |

**Validações**:
- `title` não pode ser vazio ou apenas whitespace (mesma regra de título de tarefa).
- Exclusão de meta: desvincula tarefas (`goal_id = null`), não apaga tarefas (Assumptions).

**Estado**: Meta não possui estado de conclusão nesta feature; progresso derivado das tarefas vinculadas.

---

## Task (Tarefa — nível topo)

Unidade de trabalho principal exibida na lista padrão.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `id` | UUID | sim (auto) | Identificador interno único |
| `title` | string(200) | sim | Título (FR-001, FR-002) |
| `description` | text | não | Descrição opcional |
| `priority` | enum | sim | `low` \| `medium` \| `high` (baixa, média, alta) |
| `due_date` | date | não | Data de vencimento (sem hora) |
| `status` | enum | sim | `pending` \| `completed` |
| `goal_id` | UUID | não | FK → Goal; no máximo uma meta |
| `created_at` | datetime (UTC) | sim (auto) | Usado na ordenação (nível 3) |
| `updated_at` | datetime (UTC) | sim (auto) | Última modificação |
| `completed_at` | datetime (UTC) | não | Preenchido ao concluir |

**Validações**:
- Criação/edição sem `title` válido → rejeitar (FR-002).
- Títulos duplicados permitidos (Assumptions).
- Apenas tarefas `pending` editáveis na lista padrão; concluídas editáveis na visão de histórico (FR-015).
- `parent_task_id` MUST ser `null` para tarefas de topo (distinção implícita vs Subtask).

**Transições de estado**:

```text
pending ──(complete)──► completed
completed ──(uncomplete)──► pending
```

**Ordenação (lista padrão — apenas `status=pending`, top-level)**:

| Nível | Campo | Direção |
|-------|-------|---------|
| 1 | `priority` | DESC (high > medium > low) |
| 2 | `due_date` | ASC; NULL por último |
| 3 | `created_at` | ASC |
| 4 | `id` | ASC |

---

## Subtask (Subtarefa)

Tarefa dependente de uma tarefa principal; um único nível de profundidade.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `id` | UUID | sim (auto) | Identificador interno |
| `parent_task_id` | UUID | sim | FK → Task (top-level) |
| `title` | string(200) | sim | Título |
| `status` | enum | sim | `pending` \| `completed` |
| `created_at` | datetime (UTC) | sim (auto) | |
| `updated_at` | datetime (UTC) | sim (auto) | |
| `completed_at` | datetime (UTC) | não | |

**Validações**:
- Não pode criar subtarefa sem `parent_task_id` válido (edge case: subtarefa órfã).
- Não pode aninhar subtarefa em subtarefa.
- Conclusão da tarefa principal NÃO auto-conclui subtarefas (independência FR-012).

**Herança de contexto**: subtarefa herda meta/tags da principal apenas por associação visual; não possui `goal_id` próprio.

---

## Tag (Etiqueta)

Rótulo reutilizável para classificação e filtro.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `id` | UUID | sim (auto) | Identificador interno |
| `name` | string(50) | sim | Nome da etiqueta (único case-insensitive) |
| `created_at` | datetime (UTC) | sim (auto) | |

**Validações**:
- `name` não vazio; normalização trim.
- Nomes duplicados (case-insensitive) reutilizam tag existente ou rejeitam conforme política de criação (decisão: GET-or-create na associação).

---

## Junction: task_tags

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `task_id` | UUID | FK → Task |
| `tag_id` | UUID | FK → Tag |

PK composta `(task_id, tag_id)`.

---

## Mapeamento PostgreSQL

| Campo lógico | Tipo PostgreSQL | Notas |
|--------------|-----------------|-------|
| `id` | `UUID` | `gen_random_uuid()` via DEFAULT |
| `title` | `VARCHAR(200)` | NOT NULL |
| `description` | `TEXT` | nullable |
| `priority` | `VARCHAR(10)` ou `task_priority` ENUM | valores: `low`, `medium`, `high` |
| `due_date` | `DATE` | nullable |
| `status` | `VARCHAR(10)` ou ENUM | `pending`, `completed` |
| `created_at` / `updated_at` | `TIMESTAMPTZ` | UTC; `@PrePersist`/`@PreUpdate` ou triggers |
| `completed_at` | `TIMESTAMPTZ` | nullable |

Tabelas: `goals`, `tasks`, `subtasks`, `tags`, `task_tags`.

Script inicial: `backend/src/main/resources/db/migration/V1__init_schema.sql` (Flyway).

## Índices Recomendados (PostgreSQL)

```sql
-- Listagem padrão pendente ordenada (índice parcial)
CREATE INDEX idx_tasks_pending_list
  ON tasks (status, priority DESC, due_date ASC NULLS LAST, created_at ASC, id ASC)
  WHERE parent_task_id IS NULL;

CREATE INDEX idx_tasks_goal_id ON tasks (goal_id) WHERE goal_id IS NOT NULL;
CREATE INDEX idx_subtasks_parent ON subtasks (parent_task_id);
CREATE INDEX idx_task_tags_tag ON task_tags (tag_id);
CREATE UNIQUE INDEX idx_tags_name_lower ON tags (LOWER(name));
```

> `NULLS LAST` é nativo no PostgreSQL e alinhado à regra de ordenação (tarefas sem vencimento após as com vencimento).

---

## API Representation (JSON)

### Task (response)

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Estudar para prova",
  "description": "Capítulos 3 e 4",
  "priority": "high",
  "due_date": "2026-06-10",
  "status": "pending",
  "goal_id": "660e8400-e29b-41d4-a716-446655440001",
  "tags": [
    { "id": "...", "name": "estudos" }
  ],
  "subtask_summary": {
    "total": 3,
    "completed": 1
  },
  "created_at": "2026-06-01T10:00:00Z",
  "updated_at": "2026-06-01T10:00:00Z",
  "completed_at": null
}
```

### Goal (response)

```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "title": "Formação em Python",
  "description": "Concluir curso até dezembro",
  "task_count": 5,
  "created_at": "2026-05-01T08:00:00Z",
  "updated_at": "2026-05-01T08:00:00Z"
}
```

---

## Filtros (domínio)

Aplicados sobre tarefas `pending` top-level antes da ordenação:

| Filtro | Lógica |
|--------|--------|
| `priority` | IN (valores selecionados) |
| `due_before` / `due_after` | intervalo de `due_date`; tarefas sem vencimento excluídas se filtro de data ativo |
| `tag_id` | tarefa possui TODAS as tags selecionadas (AND) |
| `goal_id` | `task.goal_id = goal_id` |

Lista vazia → resposta 200 com `items: []`, mensagem amigável no frontend (edge case).

---

## Extensão Futura (IA — FR-017)

Campos reservados (não persistidos no MVP, apenas contratos):

- `suggested_priority`: retorno efêmero de `PrioritySuggestionPort`
- `goal.progress_summary`: retorno efêmero de `GoalProgressSummaryPort`

Nenhum campo adicional no esquema DB até feature de IA ser especificada.
