# Data Model: LifeOS — Visualização em Calendário

**Date**: 2026-06-09 | **Spec**: [spec.md](./spec.md) | **Plan**: [plan.md](./plan.md)

**Persistência**: PostgreSQL 16+ — **sem alteração de schema** nesta evolução

**Referência**: [specs/001-lifeos-tasks-goals/data-model.md](../001-lifeos-tasks-goals/data-model.md)

## Delta desta evolução

O calendário **não introduz novas entidades** nem colunas. Consome o campo existente `tasks.due_date` via consultas filtradas por intervalo.

## Entidade relevante: Task (visão calendário)

| Campo | Uso no calendário |
|-------|-------------------|
| `id` | Identificação; desempate de ordenação intradiária |
| `title` | Exibição no chip/célula |
| `priority` | Cor/estilo do chip; ordenação intradiária (nível 1) |
| `due_date` | **Obrigatório** para aparecer no calendário; define a célula/dia |
| `status` | `pending` vs `completed` — estilo visual diferenciado |
| `created_at` | Ordenação intradiária (nível 2) |
| `tags` | Opcional — exibição compacta no chip (herdado de `TaskResponse`) |

**Exclusões (FR-003, FR-004)**:
- Tarefas com `due_date IS NULL` → nunca no calendário
- Subtarefas (tabela `subtasks`) → nunca no calendário
- Tarefas com `parent_task_id` preenchido → nunca no calendário

## Conceitos de aplicação (não persistidos)

### Período de calendário (`CalendarRange`)

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `start` | date (ISO) | Primeiro dia inclusivo do intervalo visível |
| `end` | date (ISO) | Último dia inclusivo do intervalo visível |
| `mode` | enum | `day` \| `week` \| `month` |

**Derivação** (frontend, locale pt-BR):
- **Mês**: `startOfMonth` → `endOfMonth`
- **Semana**: `startOfWeek` (segunda) → `endOfWeek` (domingo)
- **Dia**: `start = end = dia selecionado`

### Agrupamento por dia (`TasksByDate`)

```text
Map<YYYY-MM-DD, Task[]>
```

Cada chave contém tarefas pendentes e concluídas com `due_date` naquele dia, ordenadas por `calendarSort`.

## Consultas API (filtro por intervalo)

Equivalente a `TaskFilter.Criteria`:

| Parâmetro | Significado |
|-----------|-------------|
| `due_after` | Inclusivo — tarefa com `due_date >= due_after` |
| `due_before` | Inclusivo — tarefa com `due_date <= due_before` |

**Regra implícita**: quando qualquer filtro de data está ativo, tarefas com `due_date == null` são **excluídas** (`TaskFilter.matches`).

### Fontes de dados

| Endpoint | Status | Filtro data |
|----------|--------|-------------|
| `GET /api/v1/tasks` | `pending` | ✅ já existente |
| `GET /api/v1/tasks/completed` | `completed` | ✅ nesta evolução |

## Ordenação intradiária (mesmo `due_date`)

| Nível | Campo | Direção |
|-------|-------|---------|
| 1 | `priority` | DESC |
| 2 | `created_at` | ASC |
| 3 | `id` | ASC |

Distinto da ordenação global da lista (`TaskSortOrder` inclui `due_date` como nível 2).

## Diagrama de fluxo de dados

```text
         CalendarPage
              │
              │ due_after, due_before (do período visível)
              ▼
    ┌─────────────────────┐
    │  useCalendarTasks   │
    └─────────┬───────────┘
              │
     ┌────────┴────────┐
     ▼                 ▼
 GET /tasks      GET /tasks/completed
 (pending)       (completed + filtro novo)
     │                 │
     └────────┬────────┘
              ▼
      merge + filter(due_date != null)
              ▼
      groupBy(due_date) → render grids
```

## Compatibilidade

| Operação | Impacto no modelo |
|----------|-------------------|
| Criar tarefa sem `due_date` | Não aparece no calendário; inalterado na lista |
| Editar `due_date` via calendário | Tarefa move de célula; `PATCH` existente |
| Remover `due_date` | Tarefa some do calendário |
| Concluir tarefa | Permanece no calendário (estilo diferenciado); some da lista pendentes |
