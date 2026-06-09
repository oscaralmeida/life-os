# Tasks: LifeOS — Organização Avançada de Tarefas (Evolução 1)

**Input**: Design documents from `/specs/002-task-organization/`

**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/api-evolution.md ✅, quickstart.md ✅

**Baseline**: Feature `001-lifeos-tasks-goals` já entregue (criar, listar, concluir tarefas). Esta evolução **reutiliza** schema `V1__init_schema.sql`, domínio, controllers e grande parte da UI — tarefas focam em **validação, gaps e testes**, não em reimplementação.

**Tests**: Incluídos conforme requisito do usuário e Constituição (Princípio II): unitários, integração (Testcontainers), contrato OpenAPI, Vitest + RTL e Playwright E2E.

**Organization**: Fases por user story (P1→P3); dentro de cada fase, tarefas agrupadas por **Backend**, **Frontend**, **Integração** e **Testes**.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Pode executar em paralelo (arquivos diferentes, sem dependências pendentes)
- **[Story]**: User story (US1–US3) — omitido em Setup, Foundational e Polish
- Caminhos de arquivo explícitos em cada descrição

## Path Conventions

- **Backend**: `backend/src/main/java/com/lifeos/`, `backend/src/test/java/com/lifeos/`
- **Frontend**: `frontend/src/`, `frontend/tests/`
- **Contratos**: `specs/002-task-organization/contracts/api-evolution.md` (delta); OpenAPI canônico em `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`
- **Infra**: `docker-compose.yml` na raiz

---

## Phase 1: Setup (Validação do Ambiente)

**Purpose**: Confirmar que o monorepo, PostgreSQL e baseline estão operacionais antes da evolução.

### Backend

- [X] T001 Validar JDK 21+ configurado (`JAVA_HOME`) e build Maven em `backend/pom.xml` (requisito para testes Spring Boot 3.x)

### Frontend

- [X] T002 Validar instalação e scripts de teste em `frontend/package.json` (`npm test`, `npx playwright test`)

### Integração

- [X] T003 Validar PostgreSQL via `docker compose up -d postgres` e conexão Flyway em `backend/src/main/resources/application.yml`
- [X] T004 [P] Confirmar `VITE_API_BASE_URL` em `frontend/.env.example` apontando para `http://localhost:8080/api/v1`

### Testes

- [X] T005 Executar regressão baseline: `frontend/tests/e2e/tasks.spec.ts` (criar, ordenar por prioridade, concluir — SC-004)

**Checkpoint**: Ambiente pronto; fluxo MVP baseline verde antes de evoluir.

---

## Phase 2: Foundational (Pré-requisitos da Evolução)

**Purpose**: Auditar e validar infraestrutura compartilhada herdada de `001` — **BLOQUEIA** user stories da evolução.

**⚠️ CRITICAL**: Schema, ordenação e enricher MUST estar corretos antes de US1–US3.

### Backend

- [X] T006 Auditar schema `backend/src/main/resources/db/migration/V1__init_schema.sql` — confirmar colunas `tasks.due_date`, tabelas `tags`, `task_tags`, `subtasks` e índice `idx_tasks_pending_list` (sem migração V2)
- [X] T007 Validar `TaskSortOrder.compare()` em `backend/src/main/java/com/lifeos/domain/TaskSortOrder.java` (prioridade → vencimento nulls last → criação → id)
- [X] T008 Validar `TaskEnricher` em `backend/src/main/java/com/lifeos/application/TaskEnricher.java` (enriquecimento `tags` + `subtask_summary` em respostas)
- [X] T009 Validar query top-level em `backend/src/main/java/com/lifeos/application/usecases/ListPendingTasksUseCase.java` (exclui subtarefas da listagem — FR-011)

### Frontend

- [X] T010 Validar paridade `sortTasks()` em `frontend/src/domain/taskSort.ts` com `TaskSortOrder` do backend (FR-006)
- [X] T011 Validar tipos `Tag`, `Subtask`, `due_date` em `frontend/src/domain/types.ts`

### Testes

- [X] T012 [P] Reexecutar `backend/src/test/java/com/lifeos/unit/TaskSortOrderTest.java` e `frontend/tests/unit/taskSort.test.ts` (cenários T1–T5 da spec)
- [X] T013 [P] Reexecutar `backend/src/test/java/com/lifeos/contract/TaskSortParityTest.java` e `frontend/tests/unit/sortParity.test.ts`

**Checkpoint**: Infraestrutura compartilhada validada; evolução pode iniciar por user story.

---

## Phase 3: User Story 1 — Definir prazo de vencimento (Priority: P1) 🎯 MVP

**Goal**: Definir, alterar e remover `due_date` em tarefas; lista padrão reordena por prazo dentro da mesma prioridade; baseline preservado.

**Independent Test**: Criar tarefas com/sem vencimento, editar prazo, verificar ordem A→B→C e regressão criar/listar/concluir (spec US1).

### Testes (escrever/validar primeiro)

- [X] T014 [P] [US1] Validar teste unitário `backend/src/test/java/com/lifeos/unit/UpdateTaskUseCaseTest.java` (inclui `clearsDueDateWhenExplicitNull`)
- [X] T015 [P] [US1] Validar teste de integração `backend/src/test/java/com/lifeos/integration/TaskSortingIntegrationTest.java` (ordenação por `due_date`)
- [X] T016 [P] [US1] Validar teste de contrato `backend/src/test/java/com/lifeos/contract/TaskUpdateContractTest.java` (PATCH com `due_date`)
- [X] T017 [P] [US1] Adicionar teste em `frontend/tests/unit/TaskEditForm.test.tsx` para limpar campo vencimento (`due_date: null`)
- [X] T018 [P] [US1] Adicionar teste em `frontend/tests/unit/TaskForm.test.tsx` para envio com `due_date` preenchido

### Backend

- [X] T019 [US1] Auditar `CreateTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/CreateTaskUseCase.java` — `due_date` opcional no POST (FR-001, FR-004)
- [X] T020 [US1] Auditar `UpdateTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/UpdateTaskUseCase.java` — aceitar `due_date` e `null` para remover (FR-004)
- [X] T021 [US1] Auditar DTOs `TaskCreateRequest`/`TaskUpdate` em `backend/src/main/java/com/lifeos/application/dto/TaskDto.java` — campo `due_date` opcional

### Frontend

- [X] T022 [P] [US1] Auditar campo vencimento em `frontend/src/components/TaskForm.tsx` (criação com `due_date` opcional)
- [X] T023 [P] [US1] Auditar campo vencimento em `frontend/src/components/TaskEditForm.tsx` (edição e remoção de prazo)
- [X] T024 [US1] Auditar exibição "Vence em DD/MM/AAAA" em `frontend/src/components/TaskItem.tsx`
- [X] T025 [US1] Auditar reordenação otimista em `frontend/src/hooks/useTasks.ts` após `updateTask` (invalidação + `sortTasks`)

### Integração

- [X] T026 [US1] Validar fluxo manual criar → editar vencimento → reordenar conforme `specs/002-task-organization/quickstart.md` §4.1
- [X] T027 [US1] Adicionar E2E ordenação por vencimento em `frontend/tests/e2e/evolution-organization.spec.ts` (cenário US1: A com 10/06, B com 15/06, C sem prazo)

**Checkpoint**: US1 funcional e testável independentemente; baseline criar/listar/concluir intacto.

---

## Phase 4: User Story 2 — Etiquetar tarefas (Priority: P2)

**Goal**: Criar etiquetas reutilizáveis, associá-las na criação e edição de tarefas, exibir chips na lista; catálogo preservado ao desassociar.

**Independent Test**: Criar tag, associar na criação ou edição, remover associação, verificar chip na lista sem alterar listagem baseline (spec US2).

### Testes (escrever primeiro — devem falhar se gaps existirem)

- [X] T028 [P] [US2] Criar teste unitário `CreateTagUseCaseTest` em `backend/src/test/java/com/lifeos/unit/CreateTagUseCaseTest.java` (nome obrigatório, dedup por nome)
- [X] T029 [P] [US2] Criar teste unitário `SetTaskTagsUseCaseTest` em `backend/src/test/java/com/lifeos/unit/SetTaskTagsUseCaseTest.java` (associar, substituir conjunto, tag inexistente → 404)
- [X] T030 [P] [US2] Validar teste de contrato `backend/src/test/java/com/lifeos/contract/TagsSubtasksContractTest.java` (GET/POST `/tags`, PUT `/tasks/{id}/tags`)
- [X] T031 [P] [US2] Criar teste unitário `TagSelector.test.tsx` em `frontend/tests/unit/TagSelector.test.tsx` (selecionar, desmarcar, criar nova tag)
- [X] T032 [P] [US2] Criar teste unitário `TaskItem.test.tsx` em `frontend/tests/unit/TaskItem.test.tsx` (renderização de chips de tag)

### Backend

- [X] T033 [P] [US2] Auditar `CreateTagUseCase` em `backend/src/main/java/com/lifeos/application/usecases/CreateTagUseCase.java` (dedup case-insensitive)
- [X] T034 [P] [US2] Auditar `ListTagsUseCase` em `backend/src/main/java/com/lifeos/application/usecases/ListTagsUseCase.java`
- [X] T035 [US2] Auditar `SetTaskTagsUseCase` em `backend/src/main/java/com/lifeos/application/usecases/SetTaskTagsUseCase.java` (substituição atômica do conjunto)
- [X] T036 [P] [US2] Auditar `TagController` em `backend/src/main/java/com/lifeos/infrastructure/web/TagController.java` (GET/POST `/tags`)
- [X] T037 [US2] Auditar endpoint PUT `/tasks/{id}/tags` em `backend/src/main/java/com/lifeos/infrastructure/web/TaskController.java`

### Frontend

- [X] T038 [P] [US2] Auditar API client em `frontend/src/api/tags.ts` (`listTags`, `createTag`, `setTaskTags`)
- [X] T039 [P] [US2] Auditar hooks em `frontend/src/hooks/useTags.ts` (`useTags`, `useCreateTag`, `useSetTaskTags`)
- [X] T040 [US2] Integrar `TagSelector` em `frontend/src/components/TaskForm.tsx` (tags na **criação** — gap spec US2)
- [X] T041 [US2] Estender `handleCreate` em `frontend/src/pages/TasksPage.tsx` para chamar `setTaskTags` após `createTask` quando houver tags selecionadas
- [X] T042 [US2] Co-localizar `TagSelector` no item em edição via prop `renderEditExtras` em `frontend/src/components/TaskList.tsx` (remover painel separado em `TasksPage.tsx`)
- [X] T043 [US2] Garantir persistência de tags ao salvar edição em `frontend/src/pages/TasksPage.tsx` (`setTagsMutation` no `handleSaveEdit`)

### Integração

- [X] T044 [US2] Validar fluxo criar tarefa com tag na criação conforme `specs/002-task-organization/quickstart.md` §4.2
- [X] T045 [US2] Estender E2E em `frontend/tests/e2e/evolution-organization.spec.ts` — criar tag, salvar, verificar chip na lista após reload

**Checkpoint**: US1 + US2 independentes; tags visíveis na lista sem alterar comportamento baseline.

---

## Phase 5: User Story 3 — Decompor tarefas em subtarefas (Priority: P3)

**Goal**: Criar, concluir, reabrir e excluir subtarefas sob tarefa principal; isolamento da listagem top-level; resumo na lista.

**Independent Test**: Criar subtarefas, concluir independentemente, confirmar ausência na lista principal e resumo X/Y (spec US3).

### Testes (escrever primeiro)

- [X] T046 [P] [US3] Criar teste unitário `CreateSubtaskUseCaseTest` em `backend/src/test/java/com/lifeos/unit/CreateSubtaskUseCaseTest.java` (título obrigatório, pai inexistente → 404)
- [X] T047 [P] [US3] Criar teste unitário `UpdateSubtaskUseCaseTest` em `backend/src/test/java/com/lifeos/unit/UpdateSubtaskUseCaseTest.java` (concluir/reabrir)
- [X] T048 [P] [US3] Validar teste de integração `backend/src/test/java/com/lifeos/integration/SubtaskApiIntegrationTest.java` (subtarefas ausentes em GET `/tasks`)
- [X] T049 [P] [US3] Validar teste de contrato subtarefas em `backend/src/test/java/com/lifeos/contract/TagsSubtasksContractTest.java`
- [X] T050 [P] [US3] Validar/estender `frontend/tests/unit/SubtaskList.test.tsx` (adicionar, toggle, excluir)

### Backend

- [X] T051 [P] [US3] Auditar `CreateSubtaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/CreateSubtaskUseCase.java`
- [X] T052 [P] [US3] Auditar `ListSubtasksUseCase`, `UpdateSubtaskUseCase`, `DeleteSubtaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/`
- [X] T053 [US3] Auditar `SubtaskController` em `backend/src/main/java/com/lifeos/infrastructure/web/SubtaskController.java` (GET/POST aninhado, PATCH/DELETE `/subtasks/{id}`)
- [X] T054 [US3] Auditar `GetTaskUseCase` em `backend/src/main/java/com/lifeos/application/usecases/GetTaskUseCase.java` (detalhe com `subtasks[]` embutidas)

### Frontend

- [X] T055 [P] [US3] Auditar API client em `frontend/src/api/subtasks.ts`
- [X] T056 [P] [US3] Auditar hooks em `frontend/src/hooks/useSubtasks.ts` (`useSubtasks`, `useCreateSubtask`, `useUpdateSubtask`, `useDeleteSubtask`)
- [X] T057 [US3] Co-localizar `SubtaskList` no item em edição via `renderEditExtras` em `frontend/src/components/TaskList.tsx` (junto com `TagSelector`)
- [X] T058 [US3] Auditar resumo "Subtarefas: X/Y" em `frontend/src/components/TaskItem.tsx` (`subtask_summary`)
- [X] T059 [US3] Garantir que subtarefas só aparecem em modo edição/detalhe em `frontend/src/pages/TasksPage.tsx` (nunca na lista principal)

### Integração

- [X] T060 [US3] Validar fluxo subtarefas conforme `specs/002-task-organization/quickstart.md` §4.3
- [X] T061 [US3] Adicionar E2E em `frontend/tests/e2e/evolution-organization.spec.ts` — criar subtarefa, concluir, verificar ausência na lista principal e resumo X/Y

**Checkpoint**: US1 + US2 + US3 completas; subtarefas isoladas da listagem (FR-011, SC-003).

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Regressão baseline, validação end-to-end da evolução e documentação.

### Testes

- [X] T062 [P] Executar suite backend completa: `mvn test` em `backend/` (JDK 21)
- [X] T063 [P] Executar suite frontend: `npm test` em `frontend/`
- [X] T064 Executar E2E completo: `npx playwright test` em `frontend/tests/e2e/` (baseline + evolução)
- [X] T065 [P] Adicionar teste de regressão SC-004 em `frontend/tests/e2e/evolution-organization.spec.ts` — criar/listar/concluir tarefa **sem** vencimento, tag ou subtarefa

### Integração

- [X] T066 Validar checklist manual em `specs/002-task-organization/quickstart.md` (seções 4–6)
- [X] T067 [P] Verificar que filtros herdados de `001` (`frontend/src/components/TaskFilters.tsx`) não alteram comportamento baseline quando não utilizados

### Documentação

- [X] T068 [P] Atualizar `specs/002-task-organization/contracts/api-evolution.md` se houver divergência detectada na implementação
- [X] T069 Marcar tarefas concluídas neste arquivo e registrar checkpoint final

**Checkpoint**: Evolução 1 pronta para release; SC-001–SC-006 verificáveis.

---

## Dependencies & Execution Order

### Phase Dependencies

| Fase | Depende de | Bloqueia |
|------|------------|----------|
| Phase 1 Setup | — | Phase 2+ |
| Phase 2 Foundational | Phase 1 | US1, US2, US3 |
| Phase 3 US1 (P1) | Phase 2 | — (MVP independente) |
| Phase 4 US2 (P2) | Phase 2; recomendado US1 estável | — |
| Phase 5 US3 (P3) | Phase 2; recomendado US1+US2 | — |
| Phase 6 Polish | US1–US3 desejadas | Release |

### User Story Dependencies

```text
Foundational (Phase 2)
        │
        ├──► US1 (P1) Vencimento  [MVP — independente]
        │
        ├──► US2 (P2) Tags          [depende de tarefas baseline; beneficia US1 estável]
        │
        └──► US3 (P3) Subtarefas   [depende de edição de tarefa; integra com US2 no renderEditExtras]
```

- **US1**: Independente após Foundational; não requer tags nem subtarefas.
- **US2**: Independente em API; UI de criação de tags após `createTask` requer US1 forms estáveis.
- **US3**: Independente em API; UI compartilha `renderEditExtras` com US2 (T042 + T057 na mesma alteração de `TaskList.tsx`).

### Within Each User Story

1. Testes (validar/criar) → devem passar ou falhar explicitamente antes de fechar gaps
2. Backend (auditar/completar) → Frontend → Integração → E2E da story
3. Não alterar endpoints baseline (`POST/GET /tasks`, `PATCH /tasks/{id}/complete`)

### Parallel Opportunities

| Grupo | Tarefas paralelas |
|-------|-------------------|
| Setup | T002 ∥ T004 |
| Foundational | T012 ∥ T013; T006–T009 backend ∥ T010–T011 frontend |
| US1 testes | T014 ∥ T015 ∥ T016 ∥ T017 ∥ T018 |
| US1 frontend | T022 ∥ T023 |
| US2 testes | T028 ∥ T029 ∥ T030 ∥ T031 ∥ T032 |
| US2 backend | T033 ∥ T034 ∥ T036 |
| US2 frontend | T038 ∥ T039 (antes de T040–T043) |
| US3 testes | T046 ∥ T047 ∥ T048 ∥ T049 ∥ T050 |
| US3 backend | T051 ∥ T052 |
| US3 frontend | T055 ∥ T056 |
| Polish | T062 ∥ T063 ∥ T065 ∥ T067 ∥ T068 |

### Parallel Example: User Story 2

```bash
# Testes em paralelo (criar primeiro):
T028 CreateTagUseCaseTest ∥ T029 SetTaskTagsUseCaseTest ∥ T031 TagSelector.test.tsx

# Backend audit em paralelo:
T033 CreateTagUseCase ∥ T034 ListTagsUseCase ∥ T036 TagController

# Frontend API/hooks em paralelo (antes de TaskForm/TasksPage):
T038 api/tags.ts ∥ T039 hooks/useTags.ts
```

---

## Implementation Strategy

### MVP First (User Story 1 — Vencimento)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational
3. Completar Phase 3: US1 (testes → auditar backend → frontend → E2E vencimento)
4. **PARAR e VALIDAR**: quickstart §4.1 + regressão baseline
5. Demo/deploy incremento P1

### Entrega incremental

| Incremento | Fases | Valor entregue |
|------------|-------|----------------|
| MVP+Prazos | 1 + 2 + 3 | Vencimento + ordenação por prazo |
| +Tags | 4 | Etiquetas na criação/edição + exibição |
| +Subtarefas | 5 | Decomposição + isolamento listagem |
| Release | 6 | Regressão SC-004, E2E completo |

### Estratégia multi-dev

1. Todos: Phase 1 + 2 juntos
2. Dev A: US1 backend/testes | Dev B: US1 frontend/E2E
3. Após US1: Dev A → US2 backend | Dev B → US2 frontend (T040–T043)
4. Após US2: Dev A → US3 backend | Dev B → US3 frontend (T057–T059)
5. Todos: Phase 6 Polish

### Reaproveitamento (não reimplementar)

| Componente | Origem | Ação nesta evolução |
|------------|--------|---------------------|
| `V1__init_schema.sql` | 001 | Auditar (T006) — sem V2 |
| `TagController`, `SubtaskController` | 001 | Auditar (T036, T053) |
| `TaskForm` due_date | 001 | Auditar + testes (T022, T018) |
| `TagSelector`, `SubtaskList` | 001 | Completar integração UX (T040–T042, T057) |
| `TaskFilters` | 001 | Fora de escopo spec 002 — não remover (T067) |

---

## Notes

- Tarefas marcadas **Auditar** assumem código existente de `001`; falhas na auditoria viram correções pontuais no mesmo arquivo
- `TaskList.tsx` é ponto de coordenação US2+US3 (T042, T057) — executar sequencialmente no mesmo arquivo
- JDK 21 obrigatório para `mvn test` no Windows (T001, T062)
- Commit após cada checkpoint de user story
- Total: **69 tarefas** | US1: 14 | US2: 18 | US3: 16 | Setup+Foundational+Polish: 21
