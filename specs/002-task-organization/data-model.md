# Data Model: LifeOS — Organização Avançada de Tarefas (Evolução 1)

**Date**: 2026-06-09 | **Spec**: [spec.md](./spec.md) | **Plan**: [plan.md](./plan.md)

**Persistência**: PostgreSQL 16+ | **Migrações**: Flyway `V1__init_schema.sql` (reutilizado — sem V2)

**Referência completa**: [specs/001-lifeos-tasks-goals/data-model.md](../001-lifeos-tasks-goals/data-model.md)

## Delta desta evolução

Esta feature **não introduz novas tabelas**. O modelo abaixo documenta as entidades e campos **em escopo** da Evolução 1, com regras alinhadas à spec 002.

## Entity-Relationship Diagram (escopo Evolução 1)

```text
┌─────────────┐                 ┌─────────────┐
│    Task     │ 1          *    │  Subtask    │
│ (top-level) │────────────────►│ (1 nível)   │
│ due_date    │  parent_task_id │             │
└──────┬──────┘                 └─────────────┘
       │
       │ *        ┌─────────────┐    *    ┌─────────────┐
       └─────────►│  task_tags  │◄───────►│    Tag      │
                  └─────────────┘         └─────────────┘
```

**Regras relacionais (spec 002)**:
- Task (top-level): `parent_task_id IS NULL`; única entidade na listagem principal (FR-002, FR-011).
- Task → Subtask: 1:N; subtarefa MUST ter `parent_task_id` válido (FR-010, FR-015).
- Task ↔ Tag: N:M via `task_tags`; mesma tag não associada duas vezes à mesma tarefa (edge case spec).
- Subtarefas MUST NOT aparecer em consultas de listagem padrão de tarefas pendentes.

---

## Task (Tarefa principal) — extensão

Unidade de trabalho baseline; ganha organização temporal e associações.

| Campo | Tipo | Obrigatório | Evolução 1 |
|-------|------|-------------|------------|
| `id` | UUID | sim (auto) | Baseline |
| `title` | string(200) | sim | Baseline (FR-001) |
| `description` | text | não | Baseline |
| `priority` | enum | sim | Baseline; nível 1 da ordenação |
| `due_date` | date | **não** | **Novo uso** — FR-004, FR-005 |
| `status` | enum | sim | Baseline (`pending` \| `completed`) |
| `parent_task_id` | UUID | não | MUST ser `null` para top-level |
| `created_at` | datetime (UTC) | sim (auto) | Nível 3 da ordenação |
| `updated_at` | datetime (UTC) | sim (auto) | — |
| `completed_at` | datetime (UTC) | não | Baseline |

**Campos de resposta enriquecidos (não persistidos diretamente)**:

| Campo API | Origem | Descrição |
|-----------|--------|-----------|
| `tags` | `task_tags` + `tags` | Lista de etiquetas associadas (FR-009) |
| `subtask_summary` | agregação `subtasks` | `{ total, completed }` para exibição na lista |

**Validações (FR-004, FR-005)**:
- `due_date` opcional na criação e edição.
- `due_date = null` na edição remove o vencimento.
- Formato ISO 8601 date (`YYYY-MM-DD`); datas inválidas rejeitadas com 422.

**Ordenação lista padrão (apenas `pending`, top-level)**:

| Nível | Campo | Direção |
|-------|-------|---------|
| 1 | `priority` | DESC (high > medium > low) |
| 2 | `due_date` | ASC; NULL por último |
| 3 | `created_at` | ASC |
| 4 | `id` | ASC |

---

## Tag (Etiqueta)

Rótulo reutilizável para classificação de tarefas.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `id` | UUID | sim (auto) | Identificador interno |
| `name` | string(50) | sim | Nome único (case-insensitive) |
| `created_at` | datetime (UTC) | sim (auto) | Data de criação |

**Validações (FR-007, FR-008, FR-015)**:
- Nome não pode ser vazio ou apenas whitespace.
- `idx_tags_name_lower` impede duplicata de nome.
- Associação via `PUT /tasks/{id}/tags` substitui conjunto completo.
- Remover tag da tarefa não exclui a tag do catálogo.

**Tabela de junção `task_tags`**:

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `task_id` | UUID FK | → `tasks.id` ON DELETE CASCADE |
| `tag_id` | UUID FK | → `tags.id` ON DELETE CASCADE |
| PK | (`task_id`, `tag_id`) | Impede duplicata na mesma tarefa |

---

## Subtask (Subtarefa)

Item dependente de uma tarefa principal; um único nível.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `id` | UUID | sim (auto) | Identificador interno |
| `parent_task_id` | UUID | sim | FK → Task (top-level) |
| `title` | string(200) | sim | Título (FR-015) |
| `status` | enum | sim | `pending` \| `completed` |
| `created_at` | datetime (UTC) | sim (auto) | — |
| `updated_at` | datetime (UTC) | sim (auto) | — |
| `completed_at` | datetime (UTC) | não | Preenchido ao concluir |

**Validações (FR-010–FR-012, FR-015)**:
- `parent_task_id` MUST referenciar tarefa existente de topo.
- Título obrigatório; criação sem título rejeitada.
- Sem aninhamento (subtarefa de subtarefa fora de escopo).
- Conclusão da subtarefa independente da tarefa principal.
- Conclusão da tarefa principal NÃO auto-conclui subtarefas.

**Transições de estado**:

```text
pending ──(complete)──► completed
completed ──(uncomplete)──► pending
```

**Isolamento da listagem (FR-011)**:
- Consultas de listagem padrão filtram `parent_task_id IS NULL` em `tasks` e **não** incluem registros de `subtasks`.
- Subtarefas acessíveis via `GET /tasks/{id}` (detalhe) ou `GET /tasks/{id}/subtasks`.

---

## Índices relevantes

| Índice | Tabela | Propósito |
|--------|--------|-----------|
| `idx_tasks_pending_list` | `tasks` | Ordenação 4 níveis para lista padrão |
| `idx_subtasks_parent` | `subtasks` | Listagem por tarefa principal |
| `idx_task_tags_tag` | `task_tags` | Consultas futuras por tag |
| `idx_tags_name_lower` | `tags` | Unicidade de nome |

---

## Compatibilidade com baseline

| Operação baseline | Impacto no modelo |
|-------------------|-------------------|
| Criar tarefa sem `due_date`, tags ou subtarefas | Válido — campos opcionais permanecem null/vazios |
| Listar pendentes | Mesma query top-level; resposta enriquecida |
| Concluir tarefa | Apenas `tasks.status`; subtarefas inalteradas |
