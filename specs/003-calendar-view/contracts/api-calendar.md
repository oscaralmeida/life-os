# API Contract — Visualização em Calendário

**Date**: 2026-06-09 | **Base URL**: `/api/v1`

**OpenAPI canônico**: [specs/001-lifeos-tasks-goals/contracts/openapi.yaml](../../001-lifeos-tasks-goals/contracts/openapi.yaml)

Este documento descreve o uso de endpoints existentes para o calendário e o **único delta** de backend nesta evolução.

## Princípios

1. **Reutilizar** endpoints de tarefas — sem novo recurso `/calendar`.
2. Calendário consulta **dois** endpoints em paralelo e faz merge no frontend.
3. Filtros de data excluem automaticamente tarefas sem `due_date`.
4. Mutações (criar, editar, concluir) usam contratos existentes.

---

## Endpoints reutilizados (sem alteração de comportamento)

### GET `/tasks` — Tarefas pendentes no intervalo

**Query params para calendário**:

| Param | Exemplo | Descrição |
|-------|---------|-----------|
| `due_after` | `2026-06-01` | Primeiro dia do período (inclusivo) |
| `due_before` | `2026-06-30` | Último dia do período (inclusivo) |
| `limit` | `100` | Máximo de itens (default 50, max 100) |

**Exemplo — mês de junho/2026**:

```http
GET /api/v1/tasks?due_after=2026-06-01&due_before=2026-06-30&limit=100
```

**Response 200**: `TaskListResponse` — apenas pendentes top-level com `due_date` no intervalo.

---

### POST `/tasks` — Criar a partir do calendário

**Request** (dia pré-selecionado):

```json
{
  "title": "Revisar relatório",
  "priority": "high",
  "due_date": "2026-06-15"
}
```

**Response 201**: `Task` criada — aparece no dia correspondente após invalidação de cache.

---

### PATCH `/tasks/{taskId}` — Editar a partir do calendário

Mesmo contrato existente. Alterar ou remover `due_date` move/remove tarefa do calendário.

---

### PATCH `/tasks/{taskId}/complete` — Concluir no calendário

Mesmo contrato existente. Tarefa permanece no calendário com `status: completed`.

---

## Delta desta evolução

### GET `/tasks/completed` — **NOVO**: filtros por data

**Alteração**: adicionar query params `due_after` e `due_before` (mesma semântica de `GET /tasks`).

| Param | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `due_after` | date (ISO) | não | Vencimento a partir de (inclusivo) |
| `due_before` | date (ISO) | não | Vencimento até (inclusivo) |
| `cursor` | string | não | Paginação existente |
| `limit` | int | não | Default 50, max 100 |

**Exemplo**:

```http
GET /api/v1/tasks/completed?due_after=2026-06-01&due_before=2026-06-30&limit=100
```

**Response 200**: `TaskListResponse` — apenas concluídas top-level com `due_date` no intervalo.

**Regras**:
- Se `due_after` ou `due_before` presentes, tarefas com `due_date == null` são excluídas.
- Ordenação de concluídas permanece por `completed_at` DESC (inalterada); reordenação intradiária no cliente para exibição em célula.

**OpenAPI**: atualizar `specs/001-lifeos-tasks-goals/contracts/openapi.yaml` na fase de implementação (params em `/tasks/completed`).

---

## Fluxo do frontend (`useCalendarTasks`)

```typescript
// Pseudocódigo — não é implementação
const range = getVisibleRange(mode, anchorDate); // date-fns

const [pending, completed] = await Promise.all([
  listPendingTasks({ due_after: range.start, due_before: range.end, limit: 100 }),
  listCompletedTasks({ due_after: range.start, due_before: range.end, limit: 100 }),
]);

const calendarTasks = [...pending.items, ...completed.items]
  .filter(t => t.due_date != null);

const byDate = groupByDueDate(calendarTasks);
```

---

## Matriz requisitos → API

| Requisito | Endpoint(s) |
|-----------|-------------|
| FR-003/004 (apenas com due_date) | Filtro `due_*` + filtro client |
| FR-005 (posicionar por dia) | Agrupamento client por `due_date` |
| FR-009 (concluídas diferenciadas) | `GET /tasks/completed` + `status` |
| FR-010 (criar no dia) | `POST /tasks` com `due_date` |
| FR-011 (editar) | `PATCH /tasks/{id}` |
| FR-012 (consistência lista) | Mesmas entidades; invalidação TanStack Query |

---

## Testes de contrato recomendados

| Teste | Cobertura |
|-------|-----------|
| `TasksContractTest` (existente) | `GET /tasks?due_*` regressão |
| `CalendarCompletedFilterContractTest` (novo) | `GET /tasks/completed?due_*` |
| `CalendarTasksIntegrationTest` (novo) | Merge pending+completed no intervalo |
