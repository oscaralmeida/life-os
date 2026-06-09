# Tasks: LifeOS — Gerenciamento de Tarefas e Metas

**Input**: Design documents from `/specs/001-lifeos-tasks-goals/`

**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/openapi.yaml ✅, quickstart.md ✅

**Tests**: Incluídos conforme requisito do usuário e Constituição (Princípio II — Testabilidade Universal): unitários, integração (Testcontainers + PostgreSQL), contrato OpenAPI e frontend (Vitest + RTL + Playwright E2E).

**Organization**: Fases por user story (P1→P4); dentro de cada fase, tarefas agrupadas por **Backend**, **Frontend**, **Integração** e **Testes**. Dependências indicadas na seção final.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Pode executar em paralelo (arquivos diferentes, sem dependências pendentes)
- **[Story]**: User story (US1–US4) — omitido em Setup, Foundational e Polish
- Caminhos de arquivo explícitos em cada descrição

## Path Conventions

- **Backend**: `backend/src/main/java/com/lifeos/`, `backend/src/test/java/`, `backend/src/main/resources/`
- **Frontend**: `frontend/src/`, `frontend/tests/`
- **Contratos**: `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`
- **Infra**: `docker-compose.yml` na raiz

---

## Phase 1: Setup (Infraestrutura Compartilhada)

**Purpose**: Inicializar monorepo, PostgreSQL em todos os ambientes e projetos backend/frontend independentes.

### Backend

- [X] T001 Criar estrutura Maven Spring Boot 3.x em `backend/pom.xml` (Java 21, Spring Web, Spring Data JPA, Flyway, springdoc-openapi, Bean Validation)
- [X] T002 Criar classe principal `backend/src/main/java/com/lifeos/LifeOsApplication.java`
- [X] T003 [P] Criar pacotes Clean Architecture em `backend/src/main/java/com/lifeos/{domain,application,infrastructure}/`
- [X] T004 [P] Adicionar dependências de teste em `backend/pom.xml` (JUnit 5, Mockito, Spring Boot Test, Testcontainers PostgreSQL)

### Frontend

- [X] T005 Inicializar projeto React 18 + Vite + TypeScript em `frontend/package.json`
- [X] T006 [P] Configurar estrutura de pastas em `frontend/src/{domain,api,components,pages,hooks}/` e `frontend/tests/{unit,e2e}/`
- [X] T007 [P] Configurar TanStack Query provider em `frontend/src/main.tsx`
- [X] T008 [P] Adicionar Vitest + React Testing Library em `frontend/vite.config.ts` e `frontend/package.json`

### Integração

- [X] T009 Criar `docker-compose.yml` na raiz com serviço PostgreSQL 16 (`lifeos`/`lifeos`/`lifeos`, porta 5432)
- [X] T010 [P] Criar `frontend/.env.example` com `VITE_API_BASE_URL=http://localhost:8080/api/v1`
- [X] T011 [P] Documentar setup local em `backend/README.md` e `frontend/README.md`

**Checkpoint**: Monorepo criado; `docker compose up -d postgres` disponível.

---

## Phase 2: Foundational (Pré-requisitos Bloqueantes)

**Purpose**: Esquema PostgreSQL, domínio compartilhado (ordenação), infra REST base e cliente HTTP — **BLOQUEIA** todas as user stories.

**⚠️ CRITICAL**: Nenhuma user story inicia antes desta fase.

### Backend

- [X] T012 Criar migração Flyway `backend/src/main/resources/db/migration/V1__init_schema.sql` (tabelas `goals`, `tasks`, `subtasks`, `tags`, `task_tags` + índices conforme `data-model.md`)
- [X] T013 Configurar PostgreSQL dev em `backend/src/main/resources/application.yml` (datasource, Flyway, JPA `ddl-auto=validate`)
- [X] T014 Configurar perfil test com Testcontainers em `backend/src/test/resources/application-test.yml`
- [X] T015 [P] Implementar enums `Priority` e `TaskStatus` em `backend/src/main/java/com/lifeos/domain/`
- [X] T016 [P] Implementar entidade de domínio `Task` em `backend/src/main/java/com/lifeos/domain/Task.java`
- [X] T017 Implementar algoritmo `TaskSortOrder.compare()` em `backend/src/main/java/com/lifeos/domain/TaskSortOrder.java` (4 níveis: prioridade → vencimento → criação → id)
- [X] T018 [P] Definir porta `TaskRepository` em `backend/src/main/java/com/lifeos/application/ports/TaskRepository.java`
- [X] T019 [P] Implementar `TaskEntity` JPA em `backend/src/main/java/com/lifeos/infrastructure/persistence/TaskEntity.java`
- [X] T020 Implementar `JpaTaskRepository` + mapper em `backend/src/main/java/com/lifeos/infrastructure/persistence/JpaTaskRepository.java`
- [X] T021 Configurar beans de casos de uso em `backend/src/main/java/com/lifeos/infrastructure/config/ApplicationConfig.java`
- [X] T022 [P] Implementar `GlobalExceptionHandler` (422 validação, 404) em `backend/src/main/java/com/lifeos/infrastructure/web/GlobalExceptionHandler.java`
- [X] T023 [P] Configurar CORS restrito em `backend/src/main/java/com/lifeos/infrastructure/web/CorsConfig.java`
- [X] T024 [P] Configurar springdoc OpenAPI em `backend/src/main/java/com/lifeos/infrastructure/web/OpenApiConfig.java` apontando para `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`

### Frontend

- [X] T025 [P] Definir tipos base `Task`, `Priority`, `TaskStatus` em `frontend/src/domain/types.ts`
- [X] T026 Implementar espelho `taskSort()` em `frontend/src/domain/taskSort.ts` (paridade FR-003a com backend)
- [X] T027 [P] Implementar cliente HTTP base em `frontend/src/api/client.ts` (fetch, JSON, tratamento de erros 422)
- [X] T028 [P] Configurar roteamento base em `frontend/src/App.tsx` (layout responsivo pt-BR)

### Integração

- [X] T029 Validar conexão backend→PostgreSQL via Flyway migrate ao subir `LifeOsApplication` com `docker compose up -d postgres`

### Testes

- [X] T030 [P] Teste unitário `TaskSortOrderTest` em `backend/src/test/java/com/lifeos/unit/TaskSortOrderTest.java` (cenários da spec: T1–T5, X–Y–Z)
- [X] T031 [P] Teste unitário `taskSort.test.ts` em `frontend/tests/unit/taskSort.test.ts` (mesmos cenários de paridade)
- [X] T032 Teste de integração base Testcontainers em `backend/src/test/java/com/lifeos/integration/DatabaseIntegrationTest.java` (Flyway + conexão PostgreSQL)

**Checkpoint**: Domínio, persistência PostgreSQL e ordenação validados; API pronta para endpoints.

---

## Phase 3: User Story 1 — Gerenciar tarefas do dia a dia (Priority: P1) 🎯 MVP

**Goal**: Criar tarefas (título, descrição, prioridade), listar pendentes ordenadas e marcar como concluídas.

**Independent Test**: Criar tarefas com prioridades diferentes, verificar ordem na lista padrão e concluir uma tarefa até ela sumir da visão pendente.

### Testes (escrever primeiro — devem falhar)

- [X] T033 [P] [US1] Teste unitário `CreateTaskUseCaseTest` em `backend/src/test/java/unit/CreateTaskUseCaseTest.java` (título obrigatório FR-002)
- [X] T034 [P] [US1] Teste de integração `TaskApiIntegrationTest` em `backend/src/test/java/integration/TaskApiIntegrationTest.java` (POST/GET /tasks, PATCH complete)
- [X] T035 [P] [US1] Teste de contrato OpenAPI `TasksContractTest` em `backend/src/test/java/contract/TasksContractTest.java` (POST/GET /tasks conforme `contracts/openapi.yaml`)
- [X] T036 [P] [US1] Teste unitário `TaskForm.test.tsx` em `frontend/tests/unit/TaskForm.test.tsx` (validação título obrigatório)
- [X] T037 [P] [US1] Teste unitário `TaskList.test.tsx` em `frontend/tests/unit/TaskList.test.tsx` (ordenação local via taskSort)

### Backend

- [X] T038 [P] [US1] Implementar DTOs `TaskCreate`, `TaskResponse` em `backend/src/main/java/com/lifeos/application/dto/TaskDto.java`
- [X] T039 [P] [US1] Implementar `CreateTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/CreateTaskUseCase.java`
- [X] T040 [P] [US1] Implementar `ListPendingTasksUseCase` em `backend/src/main/java/com/lifeos/application/usecases/ListPendingTasksUseCase.java` (filtro status=pending, top-level, ordenação TaskSortOrder)
- [X] T041 [P] [US1] Implementar `CompleteTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/CompleteTaskUseCase.java`
- [X] T042 [US1] Implementar `TaskController` endpoints POST/GET `/api/v1/tasks` e PATCH `/api/v1/tasks/{id}/complete` em `backend/src/main/java/com/lifeos/infrastructure/web/TaskController.java`

### Frontend

- [X] T043 [P] [US1] Implementar funções API `createTask`, `listPendingTasks`, `completeTask` em `frontend/src/api/tasks.ts`
- [X] T044 [P] [US1] Implementar hooks TanStack Query em `frontend/src/hooks/useTasks.ts` (list, create, complete + invalidação)
- [X] T045 [P] [US1] Criar componente `TaskForm` em `frontend/src/components/TaskForm.tsx` (título, descrição, prioridade, pt-BR)
- [X] T046 [P] [US1] Criar componente `TaskList` em `frontend/src/components/TaskList.tsx` (lista ordenada, checkbox concluir)
- [X] T047 [P] [US1] Criar componente `TaskItem` em `frontend/src/components/TaskItem.tsx` (prioridade visual, ação concluir)
- [X] T048 [US1] Criar página `TasksPage` em `frontend/src/pages/TasksPage.tsx` (formulário + lista)
- [X] T049 [US1] Registrar rota `/` → `TasksPage` em `frontend/src/App.tsx`

### Integração

- [X] T050 [US1] Conectar `TasksPage` à API via `VITE_API_BASE_URL` e validar fluxo criar → listar → concluir conforme `quickstart.md`

**Checkpoint**: US1 funcional end-to-end — MVP entregável.

---

## Phase 4: User Story 2 — Prazos e edição de tarefas (Priority: P2)

**Goal**: Definir/editar data de vencimento, editar título/descrição/prioridade e consultar histórico de concluídas.

**Independent Test**: Criar tarefas com/sem vencimento, editar prazo e conteúdo, verificar reordenação; consultar tarefas concluídas em visão separada.

### Testes

- [X] T051 [P] [US2] Teste unitário `UpdateTaskUseCaseTest` em `backend/src/test/java/unit/UpdateTaskUseCaseTest.java` (edição + validação título)
- [X] T052 [P] [US2] Teste de integração ordenação com `due_date` em `backend/src/test/java/integration/TaskSortingIntegrationTest.java`
- [X] T053 [P] [US2] Teste de contrato PATCH `/tasks/{id}` e GET `/tasks/completed` em `backend/src/test/java/contract/TaskUpdateContractTest.java`
- [X] T054 [P] [US2] Teste unitário `TaskEditForm.test.tsx` em `frontend/tests/unit/TaskEditForm.test.tsx`

### Backend

- [X] T055 [P] [US2] Implementar `UpdateTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/UpdateTaskUseCase.java`
- [X] T056 [P] [US2] Implementar `ListCompletedTasksUseCase` em `backend/src/main/java/com/lifeos/application/usecases/ListCompletedTasksUseCase.java`
- [X] T057 [P] [US2] Implementar `UncompleteTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/UncompleteTaskUseCase.java`
- [X] T058 [P] [US2] Implementar `GetTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/GetTaskUseCase.java`
- [X] T059 [US2] Adicionar endpoints PATCH `/tasks/{id}`, GET `/tasks/completed`, PATCH `/tasks/{id}/uncomplete` em `backend/src/main/java/com/lifeos/infrastructure/web/TaskController.java`
- [X] T060 [US2] Adicionar DTO `TaskUpdate` em `backend/src/main/java/com/lifeos/application/dto/TaskDto.java`

### Frontend

- [X] T061 [P] [US2] Adicionar funções `updateTask`, `listCompletedTasks`, `uncompleteTask`, `getTask` em `frontend/src/api/tasks.ts`
- [X] T062 [P] [US2] Estender hooks em `frontend/src/hooks/useTasks.ts` (update, completed list, uncomplete)
- [X] T063 [P] [US2] Criar componente `TaskEditForm` em `frontend/src/components/TaskEditForm.tsx` (título, descrição, prioridade, due_date)
- [X] T064 [P] [US2] Adicionar exibição de vencimento em `frontend/src/components/TaskItem.tsx`
- [X] T065 [US2] Criar página `CompletedPage` em `frontend/src/pages/CompletedPage.tsx` (histórico FR-015)
- [X] T066 [US2] Registrar rota `/concluidas` e link de navegação em `frontend/src/App.tsx`

### Integração

- [X] T067 [US2] Validar reordenação após alterar `due_date` (backend retorna ordenado + frontend aplica taskSort em mutações otimistas)

**Checkpoint**: US1 + US2 independentes e testáveis.

---

## Phase 5: User Story 3 — Metas e vínculo com tarefas (Priority: P3)

**Goal**: Criar metas, vincular/desvincular tarefas (máximo uma meta por tarefa) e listar tarefas de uma meta.

**Independent Test**: Criar meta, vincular várias tarefas, trocar vínculo, excluir meta desvinculando tarefas.

### Testes

- [X] T068 [P] [US3] Teste unitário `LinkTaskToGoalUseCaseTest` em `backend/src/test/java/unit/LinkTaskToGoalUseCaseTest.java` (substituição de vínculo FR-008)
- [X] T069 [P] [US3] Teste de integração `GoalApiIntegrationTest` em `backend/src/test/java/integration/GoalApiIntegrationTest.java`
- [X] T070 [P] [US3] Teste de contrato `/goals` e `/tasks/{id}/goal` em `backend/src/test/java/contract/GoalsContractTest.java`
- [X] T071 [P] [US3] Teste unitário `GoalForm.test.tsx` em `frontend/tests/unit/GoalForm.test.tsx`

### Backend

- [X] T072 [P] [US3] Implementar entidade de domínio `Goal` em `backend/src/main/java/com/lifeos/domain/Goal.java`
- [X] T073 [P] [US3] Implementar `GoalEntity` + `JpaGoalRepository` em `backend/src/main/java/com/lifeos/infrastructure/persistence/`
- [X] T074 [P] [US3] Definir porta `GoalRepository` em `backend/src/main/java/com/lifeos/application/ports/GoalRepository.java`
- [X] T075 [P] [US3] Implementar `CreateGoalUseCase`, `ListGoalsUseCase`, `GetGoalUseCase` em `backend/src/main/java/com/lifeos/application/usecases/`
- [X] T076 [P] [US3] Implementar `UpdateGoalUseCase`, `DeleteGoalUseCase` (desvincula tarefas) em `backend/src/main/java/com/lifeos/application/usecases/`
- [X] T077 [P] [US3] Implementar `LinkTaskToGoalUseCase`, `UnlinkTaskFromGoalUseCase`, `ListGoalTasksUseCase` em `backend/src/main/java/com/lifeos/application/usecases/`
- [X] T078 [US3] Implementar `GoalController` em `backend/src/main/java/com/lifeos/infrastructure/web/GoalController.java` (CRUD `/goals`, GET `/goals/{id}/tasks`)
- [X] T079 [US3] Adicionar endpoints PUT/DELETE `/tasks/{id}/goal` em `backend/src/main/java/com/lifeos/infrastructure/web/TaskController.java`

### Frontend

- [X] T080 [P] [US3] Definir tipos `Goal` em `frontend/src/domain/types.ts`
- [X] T081 [P] [US3] Implementar API client em `frontend/src/api/goals.ts`
- [X] T082 [P] [US3] Implementar hooks em `frontend/src/hooks/useGoals.ts`
- [X] T083 [P] [US3] Criar componentes `GoalForm`, `GoalCard`, `GoalTaskList` em `frontend/src/components/`
- [X] T084 [P] [US3] Adicionar seletor de meta em `frontend/src/components/TaskForm.tsx` e `TaskEditForm.tsx`
- [X] T085 [US3] Criar página `GoalsPage` em `frontend/src/pages/GoalsPage.tsx` e rota `/metas` em `frontend/src/App.tsx`

### Integração

- [X] T086 [US3] Validar fluxo vincular tarefa → meta, trocar meta e excluir meta (tarefas permanecem)

**Checkpoint**: Metas integradas sem quebrar US1/US2.

---

## Phase 6: User Story 4 — Etiquetas, filtros e subtarefas (Priority: P4)

**Goal**: Tags reutilizáveis, filtros por prioridade/prazo/tags, subtarefas de um nível sob tarefa principal.

**Independent Test**: Adicionar tags, criar subtarefas, aplicar filtros; subtarefas não aparecem na lista de topo.

### Testes

- [X] T087 [P] [US4] Teste unitário `TaskFilterTest` em `backend/src/test/java/unit/TaskFilterTest.java` (priority, due range, tag AND)
- [X] T088 [P] [US4] Teste de integração `SubtaskApiIntegrationTest` em `backend/src/test/java/integration/SubtaskApiIntegrationTest.java`
- [X] T089 [P] [US4] Teste de contrato `/tags`, `/tasks/{id}/tags`, `/subtasks` em `backend/src/test/java/contract/TagsSubtasksContractTest.java`
- [X] T090 [P] [US4] Teste unitário `TaskFilters.test.tsx` em `frontend/tests/unit/TaskFilters.test.tsx`
- [X] T091 [P] [US4] Teste unitário `SubtaskList.test.tsx` em `frontend/tests/unit/SubtaskList.test.tsx`

### Backend

- [X] T092 [P] [US4] Implementar entidades `Tag`, `Subtask` de domínio em `backend/src/main/java/com/lifeos/domain/`
- [X] T093 [P] [US4] Implementar `TagEntity`, `SubtaskEntity`, `TaskTagEntity` JPA em `backend/src/main/java/com/lifeos/infrastructure/persistence/`
- [X] T094 [P] [US4] Definir portas `TagRepository`, `SubtaskRepository` em `backend/src/main/java/com/lifeos/application/ports/`
- [X] T095 [P] [US4] Implementar `CreateTagUseCase`, `ListTagsUseCase` em `backend/src/main/java/com/lifeos/application/usecases/`
- [X] T096 [P] [US4] Implementar `SetTaskTagsUseCase` em `backend/src/main/java/com/lifeos/application/usecases/SetTaskTagsUseCase.java`
- [X] T097 [P] [US4] Implementar `CreateSubtaskUseCase`, `ListSubtasksUseCase`, `UpdateSubtaskUseCase`, `DeleteSubtaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/`
- [X] T098 [US4] Estender `ListPendingTasksUseCase` com query params (`priority`, `due_before`, `due_after`, `tag_id`, `goal_id`, `cursor`, `limit`) em `backend/src/main/java/com/lifeos/application/usecases/ListPendingTasksUseCase.java`
- [X] T099 [US4] Implementar `TagController` em `backend/src/main/java/com/lifeos/infrastructure/web/TagController.java`
- [X] T100 [US4] Implementar `SubtaskController` em `backend/src/main/java/com/lifeos/infrastructure/web/SubtaskController.java`
- [X] T101 [US4] Adicionar PUT `/tasks/{id}/tags` e enriquecer `TaskResponse` com `tags` e `subtask_summary` em `backend/src/main/java/com/lifeos/infrastructure/web/TaskController.java`

### Frontend

- [X] T102 [P] [US4] Definir tipos `Tag`, `Subtask` em `frontend/src/domain/types.ts`
- [X] T103 [P] [US4] Implementar API clients em `frontend/src/api/tags.ts` e `frontend/src/api/subtasks.ts`
- [X] T104 [P] [US4] Implementar hooks em `frontend/src/hooks/useTags.ts` e `frontend/src/hooks/useSubtasks.ts`
- [X] T105 [P] [US4] Criar componente `TaskFilters` em `frontend/src/components/TaskFilters.tsx` (prioridade, prazo, tags)
- [X] T106 [P] [US4] Criar componente `TagSelector` em `frontend/src/components/TagSelector.tsx`
- [X] T107 [P] [US4] Criar componente `SubtaskList` em `frontend/src/components/SubtaskList.tsx` (dentro de detalhe da tarefa)
- [X] T108 [US4] Integrar filtros e subtarefas em `frontend/src/pages/TasksPage.tsx` (estado vazio amigável quando filtro sem resultado)

### Integração

- [X] T109 [US4] Validar que subtarefas concluídas não aparecem em GET `/tasks` mas aparecem em GET `/tasks/{id}`

**Checkpoint**: Todas as 4 user stories completas e independentemente testáveis.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: E2E, performance 10k, responsividade, docker-compose completo e validação final.

### Backend

- [X] T110 [P] Implementar paginação cursor-based em `backend/src/main/java/com/lifeos/application/usecases/ListPendingTasksUseCase.java`
- [X] T111 [P] Adicionar stubs no-op `PrioritySuggestionPort` e `GoalProgressSummaryPort` em `backend/src/main/java/com/lifeos/infrastructure/ai/`
- [X] T112 Teste de carga/performance 10k tarefas em `backend/src/test/java/integration/TaskPerformanceIntegrationTest.java` (SC-003)

### Frontend

- [X] T113 [P] Ajustar layout responsivo (320px+) em `frontend/src/App.tsx` e componentes principais (SC-005)
- [X] T114 [P] Adicionar feedback de loading/erro consistente em `frontend/src/components/` (mensagens pt-BR)

### Integração

- [X] T115 Completar `docker-compose.yml` com serviços `backend` e `frontend` além de `postgres`
- [X] T116 Validar fluxo completo descrito em `specs/001-lifeos-tasks-goals/quickstart.md` (docker compose up)

### Testes

- [X] T117 [P] Configurar Playwright em `frontend/tests/e2e/playwright.config.ts`
- [X] T118 E2E fluxo MVP em `frontend/tests/e2e/tasks.spec.ts` (criar, listar, concluir — SC-004)
- [X] T119 [P] E2E metas e tags em `frontend/tests/e2e/goals-tags.spec.ts`
- [X] T120 Teste de paridade backend↔frontend ordenação em `backend/src/test/java/contract/TaskSortParityTest.java` (FR-003a, SC-006)

**Checkpoint**: Critérios de sucesso SC-001 a SC-006 verificáveis.

---

## Dependencies & Execution Order

### Phase Dependencies

| Fase | Depende de | Bloqueia |
|------|------------|----------|
| Phase 1 Setup | — | Phase 2 |
| Phase 2 Foundational | Phase 1 | Phases 3–6 (user stories) |
| Phase 3 US1 (P1) | Phase 2 | — (MVP) |
| Phase 4 US2 (P2) | Phase 2, US1 recomendado | — |
| Phase 5 US3 (P3) | Phase 2, US1 recomendado | — |
| Phase 6 US4 (P4) | Phase 2, US1–US2 recomendado | — |
| Phase 7 Polish | US1–US4 desejadas | — |

### Dependências entre User Stories

```text
Phase 2 (Foundational)
        │
        ▼
   US1 (P1) ──► MVP
        │
        ├──► US2 (P2)  [edição/prazo/concluídas — estende Task]
        │
        ├──► US3 (P3)  [metas — FK goal_id em Task]
        │
        └──► US4 (P4)  [tags/subtarefas/filtros — depende de listagem US1]
```

- **US1**: Sem dependência de outras stories (após Foundational).
- **US2**: Estende endpoints e UI de US1; testável isoladamente com tarefas existentes.
- **US3**: Requer CRUD de tarefas (US1); meta pode existir sem tarefas.
- **US4**: Requer listagem/filtros base (US1); filtros de prazo beneficiam-se de US2.

### Dependências internas por camada (padrão repetido)

```text
Testes (falham) → Backend (domain → use cases → controllers)
                → Frontend (types → api → hooks → components → pages)
                → Integração (validação manual/E2E)
```

### Tarefas com dependência explícita

| Tarefa | Depende de |
|--------|------------|
| T020 JpaTaskRepository | T019 TaskEntity, T018 TaskRepository |
| T042 TaskController US1 | T039–T041 use cases |
| T050 Integração US1 | T042, T048, T049 |
| T059 Endpoints US2 | T055–T058 use cases |
| T078 GoalController | T075–T077 use cases |
| T098 Filtros ListPending | T040 ListPendingTasksUseCase |
| T101 TaskResponse enriquecido | T092–T097 tags/subtasks |
| T115 docker-compose completo | Backend + Frontend buildáveis |
| T118 E2E MVP | T050 |

### Parallel Opportunities

**Phase 1** — T003, T004, T006, T007, T008, T010, T011 em paralelo após T001/T005.

**Phase 2** — T015+T016 ∥ T025; T022+T023+T024 ∥ T027+T028; T030+T031 em paralelo.

**Por User Story** — Bloco **Testes** (marcados [P]) ∥ início do **Backend** domain/DTOs; componentes Frontend [P] após API client.

**Entre stories** — Com Foundational completo, times diferentes podem avançar US2/US3 em paralelo após US1 backend estabilizado.

### Parallel Example: User Story 1

```bash
# Testes em paralelo (devem falhar inicialmente):
T033 CreateTaskUseCaseTest ∥ T034 TaskApiIntegrationTest ∥ T035 TasksContractTest
T036 TaskForm.test.tsx ∥ T037 TaskList.test.tsx

# Backend use cases em paralelo:
T039 CreateTaskUseCase ∥ T040 ListPendingTasksUseCase ∥ T041 CompleteTaskUseCase

# Frontend componentes em paralelo (após T043 api/tasks.ts):
T045 TaskForm ∥ T046 TaskList ∥ T047 TaskItem
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational (**crítico**)
3. Completar Phase 3: US1 (testes → backend → frontend → integração)
4. **PARAR e VALIDAR**: testes US1 verdes + fluxo manual quickstart
5. Demo/deploy MVP

### Entrega incremental

| Incremento | Fases | Valor entregue |
|------------|-------|----------------|
| MVP | 1 + 2 + 3 | Criar, listar, concluir tarefas |
| +Prazos | 4 | Edição, vencimento, histórico |
| +Metas | 5 | Objetivos de longo prazo |
| +Organização | 6 | Tags, filtros, subtarefas |
| Produção-ready | 7 | E2E, performance, docker-compose |

### Estratégia multi-dev

1. Todos: Phase 1 + 2 juntos
2. Dev A: US1 backend | Dev B: US1 frontend (após T027 client base)
3. Após US1: Dev A → US2 backend | Dev B → US3 frontend | Dev C → US4 testes
4. Todos: Phase 7 polish

---

## Notes

- PostgreSQL é **obrigatório** em dev, test (Testcontainers) e produção — sem SQLite/H2 para persistência principal
- Contrato OpenAPI em `specs/001-lifeos-tasks-goals/contracts/openapi.yaml` é fonte de verdade da API REST
- Algoritmo de ordenação MUST ser idêntico em `TaskSortOrder.java` e `taskSort.ts` — validar com T030, T031, T120
- Subtarefas: um nível apenas; não aparecem em GET `/tasks`
- Mensagens de UI e validação em português (Brasil)
- Commit após cada tarefa ou grupo lógico; parar em checkpoints para validar story independente
