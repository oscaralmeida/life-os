# Implementation Plan: LifeOS — Organização Avançada de Tarefas (Evolução 1)

**Branch**: `002-task-organization` | **Date**: 2026-06-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/002-task-organization/spec.md`

## Summary

Esta evolução **estende** o LifeOS já entregue (criar, listar e concluir tarefas) com três capacidades de organização: **data de vencimento**, **etiquetas (tags)** e **subtarefas**. A abordagem é **incremental e compatível**: nenhum endpoint ou fluxo baseline é alterado em comportamento; apenas se adicionam campos opcionais, entidades associadas e UI complementar.

O monorepo existente (`backend/` Spring Boot + `frontend/` React + PostgreSQL via Flyway) **já contém** o esquema relacional (`V1__init_schema.sql`), domínio, casos de uso, controllers REST e grande parte da UI herdada da feature `001-lifeos-tasks-goals`. O plano desta evolução prioriza **validação, completude de UX e testes de regressão** sobre reimplementação.

Abordagem técnica: reutilizar `TaskSortOrder` / `taskSort.ts` para ordenação por vencimento; expor tags via `PUT /tasks/{id}/tags` e subtarefas via recursos aninhados; enriquecer `TaskResponse` com `tags` e `subtask_summary` sem mudar contratos baseline de criação/listagem/conclusão.

## Technical Context

**Language/Version**: Java 21 LTS (backend), TypeScript 5.x (frontend)

**Primary Dependencies**: Spring Boot 3.x, Spring Web, Spring Data JPA, Flyway, springdoc-openapi (backend); React 18, Vite, TanStack Query (frontend)

**Storage**: PostgreSQL 16+ — esquema `V1__init_schema.sql` já inclui `due_date`, `tags`, `task_tags`, `subtasks`; **sem migração V2 obrigatória** nesta evolução

**Testing**: JUnit 5 + Mockito (backend unit); Spring Boot Test + Testcontainers PostgreSQL (integração); springdoc/OpenAPI contract tests; Vitest + React Testing Library (frontend unit); Playwright (E2E regressão + evolução)

**Target Platform**: Backend JVM (Linux/container ou Windows dev); Frontend navegadores modernos; viewport mínimo 320px

**Project Type**: Web application (backend API + frontend SPA) — estrutura existente preservada

**Performance Goals**: Lista padrão ≤ 2 s para até 1.000 pendentes (SC-002); operações de vencimento/tag/subtarefa ≤ 5 s com 10.000 registros (SC-006)

**Constraints**:
- Baseline FR-001–FR-003 intocado: criar/listar/concluir tarefas principais sem exigir vencimento, tags ou subtarefas
- Subtarefas MUST NOT aparecer em GET `/tasks` (apenas top-level `parent_task_id IS NULL`)
- Ordenação determinística 4 níveis com paridade backend/frontend (FR-006)
- Filtros por tag/prazo **fora do escopo** da spec 002 (código herdado de 001 permanece, mas não é requisito desta entrega)
- Contrato OpenAPI canônico em `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`; delta documentado em [contracts/api-evolution.md](./contracts/api-evolution.md)

**Scale/Scope**: 3 user stories (P1–P3); ~8 endpoints REST relevantes; 3 entidades novas no domínio (Tag, Subtask, campo `due_date` em Task); MVP single-tenant

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Reference: `.specify/memory/constitution.md` (LifeOS v1.0.0)

- [x] **I. Simplicidade**: Extensão sobre CRUD existente; UI incremental (campos opcionais + painel de edição); sem novas apps ou frameworks
- [x] **II. Testabilidade**: Cada US (vencimento, tags, subtarefas) tem cenários de aceite independentes mapeados para testes unitários, integração e E2E
- [x] **III. REST**: Recursos `/tasks`, `/tags`, `/tasks/{id}/subtasks`, `/subtasks/{id}`; verbos semânticos; OpenAPI documentado
- [x] **IV. Extensibilidade**: Novas entidades via portas (`TagRepository`, `SubtaskRepository`); endpoints aditivos; sem breaking changes em `/api/v1/`
- [x] **V. Clean Architecture**: Domínio puro (`Tag`, `Subtask`, `TaskSortOrder`); casos de uso na aplicação; controllers/JPA na infraestrutura — padrão já estabelecido em 001
- [x] **VI. IA-ready**: Sem IA nesta evolução; núcleo de tarefas permanece desacoplado
- [x] **VII. Segurança**: MVP sem auth (herdado); validação Bean Validation; mensagens pt-BR sem vazamento de stack trace
- [x] **VIII. Performance**: Índice `idx_tasks_pending_list` cobre ordenação; listagem top-level com filtro `parent_task_id IS NULL`; metas SC-002/SC-006

> Revalidação pós-design (Phase 1): todos os gates atendidos. Nenhuma violação exige Complexity Tracking adicional.

## Project Structure

### Documentation (this feature)

```text
specs/002-task-organization/
├── plan.md              # Este arquivo
├── research.md          # Decisões de evolução incremental
├── data-model.md        # Entidades e regras (reuso + delta)
├── quickstart.md        # Validação local da evolução
├── contracts/           # Contrato API da evolução
│   └── api-evolution.md
└── tasks.md             # Gerado por /speckit-tasks
```

### Source Code (repository root — sem alteração estrutural)

```text
backend/
├── src/main/java/com/lifeos/
│   ├── domain/              # Task, Tag, Subtask, TaskSortOrder
│   ├── application/         # Use cases + portas + TaskEnricher
│   └── infrastructure/
│       ├── web/             # TaskController, TagController, SubtaskController
│       └── persistence/     # JPA entities, repos, mappers
├── src/main/resources/db/migration/
│   └── V1__init_schema.sql  # Schema completo (sem V2 nesta evolução)
└── src/test/java/com/lifeos/
    ├── unit/
    ├── integration/
    └── contract/

frontend/
├── src/
│   ├── domain/              # types.ts, taskSort.ts
│   ├── api/                 # tasks.ts, tags.ts, subtasks.ts
│   ├── components/          # TaskForm, TaskEditForm, TagSelector, SubtaskList, TaskItem
│   ├── pages/               # TasksPage
│   └── hooks/               # useTasks, useTags, useSubtasks
└── tests/
    ├── unit/
    └── e2e/
```

**Structure Decision**: Reutilizar layout **Web application** de `001-lifeos-tasks-goals`. Esta evolução adiciona/modifica arquivos dentro das pastas existentes; não cria novos módulos Maven/npm.

## Architecture Overview

```text
┌─────────────────┐     HTTP/JSON      ┌──────────────────────────────┐
│    Frontend     │ ◄────────────────► │         Backend              │
│  React + Vite   │   /api/v1/*        │  TaskController (baseline+)  │
│  TanStack Query │                    │  TagController (novo uso)      │
└─────────────────┘                    │  SubtaskController (novo uso)  │
                                       │         │                    │
                                       │  Application (use cases)     │
                                       │         │                    │
                                       │  Domain (Task, Tag, Subtask) │
                                       │         │                    │
                                       │  PostgreSQL (V1 schema)      │
                                       └──────────────────────────────┘
```

### Fluxo de integração — Evolução 1

| Fluxo | Frontend | Backend | Persistência |
|-------|----------|---------|--------------|
| **Criar tarefa com vencimento** | `TaskForm` → `POST /tasks` com `due_date` opcional | `CreateTaskUseCase` | `tasks.due_date` |
| **Editar vencimento** | `TaskEditForm` → `PATCH /tasks/{id}` | `UpdateTaskUseCase` | `tasks.due_date` (null = remover) |
| **Listar ordenado** | `taskSort()` local + GET `/tasks` | `ListPendingTasksUseCase` + `TaskSortOrder` | Query top-level pending |
| **Associar tags** | `TagSelector` → `PUT /tasks/{id}/tags` | `SetTaskTagsUseCase` | `task_tags` |
| **Criar tag** | `TagSelector` → `POST /tags` | `CreateTagUseCase` | `tags` (dedup por nome) |
| **Criar subtarefa** | `SubtaskList` → `POST /tasks/{id}/subtasks` | `CreateSubtaskUseCase` | `subtasks` |
| **Concluir subtarefa** | checkbox → `PATCH /subtasks/{id}` | `UpdateSubtaskUseCase` | `subtasks.status` |

**Paridade de ordenação (FR-006)**: após mutações otimistas no frontend, `sortTasks()` em `frontend/src/domain/taskSort.ts` MUST produzir a mesma sequência que `TaskSortOrder` no backend.

## REST API — Escopo da Evolução

Base URL: `/api/v1` — **inalterada**.

| Recurso | Métodos | Status | Descrição |
|---------|---------|--------|-----------|
| `/tasks` | GET, POST | **Estendido** | POST aceita `due_date` opcional; GET retorna `tags` + `subtask_summary` enriquecidos |
| `/tasks/{id}` | GET, PATCH | **Estendido** | PATCH aceita `due_date`; GET detalhe inclui `subtasks[]` |
| `/tasks/{id}/tags` | PUT | **Novo uso** | Substituir conjunto de tags da tarefa |
| `/tasks/{id}/subtasks` | GET, POST | **Novo uso** | Listar/criar subtarefas |
| `/subtasks/{id}` | PATCH, DELETE | **Novo uso** | Concluir/reabrir/excluir subtarefa |
| `/tags` | GET, POST | **Novo uso** | Catálogo de etiquetas reutilizáveis |
| `/tasks/{id}/complete` | PATCH | **Baseline** | Sem alteração de comportamento |
| `/tasks/completed` | GET | **Baseline** | Sem alteração de comportamento |

Detalhes: [contracts/api-evolution.md](./contracts/api-evolution.md) e OpenAPI completo em `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`.

## Data Model — Resumo

Ver [data-model.md](./data-model.md).

| Entidade | Alteração nesta evolução |
|----------|------------------------|
| **Task** | Campo `due_date` (já no schema); enriquecimento de resposta com `tags`, `subtask_summary` |
| **Tag** | Tabela `tags` + junção `task_tags` (já no schema) |
| **Subtask** | Tabela `subtasks` separada (já no schema); isolada da listagem top-level |

**Migração**: nenhuma nova migração Flyway necessária se `V1__init_schema.sql` já foi aplicada.

## Impacto no Baseline (compatibilidade)

| Funcionalidade baseline | Impacto | Garantia |
|-------------------------|---------|----------|
| POST `/tasks` (título, descrição, prioridade) | Aditivo: `due_date` opcional | Request sem `due_date` comporta-se como antes (FR-001) |
| GET `/tasks` (lista pendentes) | Aditivo: campos `tags`, `subtask_summary` na resposta; mesma lista top-level | Subtarefas excluídas por query (FR-011) |
| PATCH `/tasks/{id}/complete` | Nenhum | Tarefa principal concluída independente de subtarefas (FR-003) |
| Ordenação por prioridade | Reforço: vencimento como 2º critério | Prioridade continua sendo nível 1 (spec 002) |
| UI criar/listar/concluir | Aditivo: campos e painéis opcionais | Ações existentes preservadas (FR-014) |

## Implementation Phases (referência para /speckit-tasks)

| Fase | Escopo | User Story | Prioridade |
|------|--------|------------|------------|
| **E1** | Validar/completar vencimento end-to-end (forms, ordenação, testes) | US1 — Prazos | P1 |
| **E2** | Tags: API + UI criação/edição + persistência + testes | US2 — Etiquetas | P2 |
| **E3** | Subtarefas: API + UI detalhe + isolamento listagem + testes | US3 — Subtarefas | P3 |
| **E4** | Regressão baseline (SC-004), E2E evolução, polish UX | Polish | — |

### Estado atual vs. trabalho restante

| Componente | Estado | Trabalho restante |
|------------|--------|-------------------|
| Schema PostgreSQL | ✅ Completo | Validar índices em ambiente dev |
| Backend due_date | ✅ Completo | Testes de regressão |
| Backend tags/subtasks | ✅ Completo | Unit tests use cases (gaps) |
| Frontend due_date | ✅ Completo | E2E ordenação por prazo |
| Frontend tags | ⚠️ Parcial | TagSelector na **criação**; UX inline na edição |
| Frontend subtasks | ⚠️ Parcial | Integrar SubtaskList no fluxo de edição inline |
| Testes E2E evolução | ⚠️ Parcial | `evolution-organization.spec.ts` |
| Testes unit Tag/Subtask | ❌ Ausente | `CreateTagUseCaseTest`, `SetTaskTagsUseCaseTest`, `CreateSubtaskUseCaseTest` |

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Nenhuma | — | — |

## Generated Artifacts

| Artifact | Path | Status |
|----------|------|--------|
| Research | [research.md](./research.md) | ✅ Gerado |
| Data Model | [data-model.md](./data-model.md) | ✅ Gerado |
| API Contract | [contracts/api-evolution.md](./contracts/api-evolution.md) | ✅ Gerado |
| Quickstart | [quickstart.md](./quickstart.md) | ✅ Gerado |
