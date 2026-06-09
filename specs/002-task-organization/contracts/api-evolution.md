# API Contract — Evolução 1: Organização de Tarefas

**Date**: 2026-06-09 | **Base URL**: `/api/v1`

**OpenAPI completo (fonte de verdade)**: [specs/001-lifeos-tasks-goals/contracts/openapi.yaml](../../001-lifeos-tasks-goals/contracts/openapi.yaml)

Este documento descreve os endpoints e payloads **relevantes para a Evolução 1** (vencimento, tags, subtarefas), com ênfase em compatibilidade retroativa.

## Princípios de compatibilidade

1. Endpoints baseline (`POST/GET /tasks`, `PATCH /tasks/{id}/complete`) permanecem funcionais.
2. Novos campos em request/response são **opcionais** ou **aditivos**.
3. Códigos de status e formato de erro inalterados (`422` validação, `404` não encontrado).
4. Subtarefas nunca retornam em `GET /tasks` (lista top-level).

---

## Tarefas — extensões

### POST `/tasks` — Criar tarefa

**Baseline preservado**. Campo adicional opcional:

```json
{
  "title": "Estudar Spring",
  "description": "Capítulo 3",
  "priority": "high",
  "due_date": "2026-06-15"
}
```

| Campo | Tipo | Obrigatório | Notas |
|-------|------|-------------|-------|
| `title` | string | sim | Baseline |
| `description` | string | não | Baseline |
| `priority` | enum | sim | `low` \| `medium` \| `high` |
| `due_date` | date (ISO) | **não** | Evolução 1 — omitir = sem prazo |

**Response 201**: `Task` com `due_date`, `tags: []`, `subtask_summary: { total: 0, completed: 0 }`.

---

### PATCH `/tasks/{taskId}` — Editar tarefa

**Baseline preservado**. Campo adicional:

```json
{
  "due_date": "2026-06-20"
}
```

| Campo | Tipo | Notas |
|-------|------|-------|
| `due_date` | date \| null | `null` remove vencimento |

---

### GET `/tasks` — Listar pendentes

**Baseline preservado** (mesma lista top-level ordenada).

**Response 200** — campos aditivos por item:

```json
{
  "items": [
    {
      "id": "uuid",
      "title": "Tarefa",
      "priority": "high",
      "due_date": "2026-06-10",
      "status": "pending",
      "tags": [
        { "id": "uuid", "name": "estudo" }
      ],
      "subtask_summary": { "total": 2, "completed": 1 }
    }
  ],
  "next_cursor": null
}
```

**Garantia FR-011**: itens de `subtasks` **não** aparecem em `items`.

**Ordenação**: prioridade DESC → `due_date` ASC (nulls last) → `created_at` ASC → `id` ASC.

---

### GET `/tasks/{taskId}` — Detalhe

**Response 200** — inclui subtarefas embutidas:

```json
{
  "id": "uuid",
  "title": "Tarefa principal",
  "due_date": "2026-06-10",
  "tags": [{ "id": "uuid", "name": "estudo" }],
  "subtasks": [
    {
      "id": "uuid",
      "title": "Passo 1",
      "status": "completed"
    }
  ],
  "subtask_summary": { "total": 1, "completed": 1 }
}
```

---

### PATCH `/tasks/{taskId}/complete` — Concluir

**Sem alteração**. Tarefa principal concluída independente de subtarefas pendentes.

---

## Etiquetas

### GET `/tags` — Listar catálogo

**Response 200**:

```json
{
  "items": [
    { "id": "uuid", "name": "estudo", "created_at": "2026-06-09T12:00:00Z" }
  ]
}
```

---

### POST `/tags` — Criar etiqueta

**Request**:

```json
{ "name": "estudo" }
```

**Response 201**: tag criada ou existente (dedup por nome case-insensitive).

**Erros**: `422` se nome vazio.

---

### PUT `/tasks/{taskId}/tags` — Associar etiquetas

Substitui o conjunto completo de tags da tarefa.

**Request**:

```json
{ "tag_ids": ["uuid-1", "uuid-2"] }
```

**Response 200**: `Task` enriquecida com `tags` atualizadas.

**Erros**:
- `404` tarefa ou tag inexistente
- PK `task_tags` impede tag duplicada na mesma tarefa

**Nota**: tags não são enviadas no `POST /tasks`; associar após criação ou na edição.

---

## Subtarefas

### GET `/tasks/{taskId}/subtasks` — Listar

**Response 200**:

```json
{
  "items": [
    {
      "id": "uuid",
      "parent_task_id": "uuid",
      "title": "Passo 1",
      "status": "pending",
      "created_at": "...",
      "updated_at": "...",
      "completed_at": null
    }
  ]
}
```

---

### POST `/tasks/{taskId}/subtasks` — Criar

**Request**:

```json
{ "title": "Passo 1" }
```

**Response 201**: subtarefa criada.

**Erros**:
- `404` se tarefa principal não existe
- `422` / `400` se título vazio

---

### PATCH `/subtasks/{subtaskId}` — Atualizar

**Request** (concluir/reabrir):

```json
{ "status": "completed" }
```

**Response 200**: subtarefa atualizada.

---

### DELETE `/subtasks/{subtaskId}` — Excluir

**Response 204**: subtarefa removida.

---

## Matriz de requisitos → endpoints

| Requisito | Endpoint(s) |
|-----------|-------------|
| FR-001 (criar baseline) | `POST /tasks` |
| FR-002 (listar baseline) | `GET /tasks` |
| FR-003 (concluir baseline) | `PATCH /tasks/{id}/complete` |
| FR-004 (vencimento) | `POST /tasks`, `PATCH /tasks/{id}` |
| FR-005/FR-006 (ordenação) | `GET /tasks` + `taskSort` frontend |
| FR-007/FR-008 (tags) | `POST /tags`, `PUT /tasks/{id}/tags` |
| FR-009 (exibir tags) | `GET /tasks`, `GET /tasks/{id}` |
| FR-010–FR-012 (subtarefas) | `POST/GET /tasks/{id}/subtasks`, `PATCH/DELETE /subtasks/{id}` |
| FR-011 (isolamento) | `GET /tasks` exclui subtarefas |

---

## Testes de contrato recomendados

| Teste existente | Cobertura |
|-----------------|-----------|
| `TagsSubtasksContractTest` | `/tags`, `/tasks/{id}/tags`, `/subtasks` |
| `SubtaskApiIntegrationTest` | Isolamento listagem + CRUD subtarefas |
| `TaskSortingIntegrationTest` | Ordenação por `due_date` |
| `TaskUpdateContractTest` | PATCH com `due_date` |
| `TasksContractTest` | Regressão baseline POST/GET |
