# Tasks: LifeOS — Visualização em Calendário

**Input**: Design documents from `/specs/003-calendar-view/`

**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/api-calendar.md ✅, quickstart.md ✅

**Baseline**: Features `001-lifeos-tasks-goals` e `002-task-organization` entregues. Esta evolução é **predominantemente frontend**; backend recebe apenas extensão de filtro em `GET /tasks/completed`.

**Tests**: Incluídos conforme requisito do usuário e Constituição (Princípio II): unitários, integração, contrato e Vitest + RTL + Playwright E2E.

**Organization**: Fases por user story (P1→P3); dentro de cada fase, tarefas agrupadas por **Frontend**, **Backend**, **Integração** e **Testes**. Prioridade em UI/UX.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Pode executar em paralelo (arquivos diferentes, sem dependências pendentes)
- **[Story]**: User story (US1–US3) — omitido em Setup, Foundational e Polish
- Caminhos de arquivo explícitos em cada descrição

## Path Conventions

- **Backend**: `backend/src/main/java/com/lifeos/`, `backend/src/test/java/com/lifeos/`
- **Frontend**: `frontend/src/`, `frontend/tests/`
- **Contratos**: `specs/003-calendar-view/contracts/api-calendar.md`; OpenAPI em `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`
- **Estilos**: `frontend/src/index.css` (ou folha dedicada `calendar.css` se preferir modularização)

---

## Phase 1: Setup (Preparação Frontend)

**Purpose**: Adicionar dependências e validar APIs existentes antes do calendário.

### Frontend

- [X] T001 Adicionar dependência `date-fns` em `frontend/package.json`
- [X] T002 [P] Confirmar tipos `due_date` e `TaskFilters` em `frontend/src/domain/types.ts` (reutilizar sem alteração de contrato)

### Integração

- [X] T003 Validar `GET /tasks?due_after&due_before` via `frontend/src/api/tasks.ts` — `listPendingTasks` já monta query params
- [X] T004 Auditar gap: `listCompletedTasks` em `frontend/src/api/tasks.ts` **não** envia filtros de data (preparar extensão em C0)

### Testes

- [X] T005 Executar regressão baseline lista: `frontend/tests/e2e/tasks.spec.ts` (SC-007)

**Checkpoint**: Ambiente pronto; API de pendentes com filtro de data confirmada.

---

## Phase 2: Foundational — Backend filtro em concluídas (C0)

**Purpose**: Habilitar tarefas concluídas no calendário — **BLOQUEIA** carregamento completo do calendário (US1 cenário concluídas).

**⚠️ CRITICAL**: US1 exige pendentes + concluídas no intervalo; sem C0 o calendário fica incompleto.

### Testes (escrever primeiro)

- [X] T006 [P] Criar teste unitário `CompletedTaskFilterTest` em `backend/src/test/java/com/lifeos/unit/CompletedTaskFilterTest.java` (reutilizar `TaskFilter.matches` para concluídas com `due_*`)
- [X] T007 [P] Criar teste de integração `CalendarTasksIntegrationTest` em `backend/src/test/java/com/lifeos/integration/CalendarTasksIntegrationTest.java` (pending + completed no mesmo intervalo)
- [X] T008 [P] Estender teste de contrato em `backend/src/test/java/com/lifeos/contract/TaskUpdateContractTest.java` ou novo `CalendarCompletedContractTest.java` para `GET /tasks/completed?due_after&due_before`

### Backend

- [X] T009 Criar `CompletedTaskQuery` em `backend/src/main/java/com/lifeos/application/usecases/CompletedTaskQuery.java` (espelho de `PendingTaskQuery` com `due_before`/`due_after`)
- [X] T010 Estender `ListCompletedTasksUseCase` em `backend/src/main/java/com/lifeos/application/usecases/ListCompletedTasksUseCase.java` — aplicar `TaskFilter.matches` quando filtros de data ativos
- [X] T011 Adicionar params `due_before` e `due_after` em `GET /tasks/completed` em `backend/src/main/java/com/lifeos/infrastructure/web/TaskController.java`
- [X] T012 Atualizar wiring em `backend/src/main/java/com/lifeos/infrastructure/config/ApplicationConfig.java` se necessário

### Integração

- [X] T013 Estender `listCompletedTasks` em `frontend/src/api/tasks.ts` para aceitar `TaskFilters` (`due_after`, `due_before`, `limit`)
- [X] T014 [P] Documentar params em `specs/001-lifeos-tasks-goals/contracts/openapi.yaml` (seção `/tasks/completed`)

**Checkpoint**: `GET /tasks/completed?due_after=…&due_before=…` funcional; testes verdes.

---

## Phase 3: User Story 1 — Calendário mensal (Priority: P1) 🎯 MVP

**Goal**: Exibir tarefas com vencimento em grade mensal; excluir tarefas sem data; diferenciar concluídas; ordenação intradiária.

**Independent Test**: Criar tarefas com vencimentos no mês, abrir calendário, verificar posicionamento por dia e ausência de tarefas sem `due_date` (spec US1).

### Testes (escrever primeiro)

- [X] T015 [P] [US1] Criar testes em `frontend/tests/unit/calendar.test.ts` para `getMonthRange`, `groupTasksByDate`, locale pt-BR (segunda = início da semana)
- [X] T016 [P] [US1] Criar testes em `frontend/tests/unit/calendarSort.test.ts` para ordenação intradiária (prioridade → criação → id)
- [X] T017 [P] [US1] Criar teste `CalendarTaskChip.test.tsx` em `frontend/tests/unit/CalendarTaskChip.test.tsx` (pendente vs concluída, prioridade visual)

### Frontend — Domínio e dados

- [X] T018 [P] [US1] Implementar utilitários de período em `frontend/src/domain/calendar.ts` (`getMonthRange`, `formatPeriodLabel`, locale `pt-BR`)
- [X] T019 [P] [US1] Implementar `calendarSort` e `groupTasksByDate` em `frontend/src/domain/calendarSort.ts`
- [X] T020 [US1] Implementar hook `useCalendarTasks` em `frontend/src/hooks/useCalendarTasks.ts` (parallel fetch pending+completed, merge, filtro `due_date != null`)

### Frontend — UI calendário mensal

- [X] T021 [P] [US1] Criar `CalendarTaskChip` em `frontend/src/components/calendar/CalendarTaskChip.tsx` (título, prioridade, estado concluída atenuado/riscado)
- [X] T022 [US1] Criar `MonthCalendar` em `frontend/src/components/calendar/MonthCalendar.tsx` (grade 7 colunas, células por dia, overflow "+N tarefas")
- [X] T023 [US1] Criar `CalendarPage` em `frontend/src/pages/CalendarPage.tsx` (estado inicial: modo mensal, mês corrente)
- [X] T024 [US1] Adicionar rota **Calendário** em `frontend/src/App.tsx` sem alterar `TasksPage`
- [X] T025 [US1] Adicionar estilos de calendário em `frontend/src/index.css` (grid mensal, chips, célula hoje, responsivo base)

### Integração

- [X] T026 [US1] Validar fluxo manual US1 conforme `specs/003-calendar-view/quickstart.md` §3
- [X] T027 [US1] Garantir que tarefas sem `due_date` nunca renderizam em `MonthCalendar` (filtro em `useCalendarTasks` + assert em teste)

**Checkpoint**: MVP calendário mensal funcional; lista padrão inalterada.

---

## Phase 4: User Story 2 — Navegação e visões semanal/diária (Priority: P2)

**Goal**: Navegar entre períodos; alternar diário/semanal/mensal; botão "Hoje"; contexto temporal coerente.

**Independent Test**: Alternar modos, avançar/retroceder períodos, acionar "Hoje" e verificar tarefas do intervalo correto (spec US2).

### Testes

- [X] T028 [P] [US2] Estender `frontend/tests/unit/calendar.test.ts` com `getWeekRange`, `getDayRange`, navegação `addMonths`/`addWeeks`/`addDays`
- [X] T029 [P] [US2] Criar teste `CalendarToolbar.test.tsx` em `frontend/tests/unit/CalendarToolbar.test.tsx` (troca de modo, prev/next, "Hoje")

### Frontend

- [X] T030 [P] [US2] Estender `frontend/src/domain/calendar.ts` com `getWeekRange` e `getDayRange` (semana segunda–domingo)
- [X] T031 [US2] Criar `CalendarToolbar` em `frontend/src/components/calendar/CalendarToolbar.tsx` (label período, ◀ ▶, modos Dia/Semana/Mês, botão "Hoje")
- [X] T032 [US2] Criar `WeekCalendar` em `frontend/src/components/calendar/WeekCalendar.tsx` (7 colunas ou lista por dia da semana)
- [X] T033 [US2] Criar `DayCalendar` em `frontend/src/components/calendar/DayCalendar.tsx` (lista completa do dia, sem overflow truncado)
- [X] T034 [US2] Integrar toolbar e troca de modos em `frontend/src/pages/CalendarPage.tsx` (estado `viewMode` + `anchorDate`)
- [X] T035 [US2] Atualizar `useCalendarTasks` para recalcular `due_after`/`due_before` conforme modo ativo
- [X] T036 [US2] Implementar responsividade: viewport &lt; 768px padrão semanal; &lt; 480px padrão diário em `CalendarPage.tsx`

### Integração

- [X] T037 [US2] Validar navegação virada de ano (dez → jan) e semana ISO em testes unitários
- [X] T038 [US2] Validar fluxo manual US2 conforme `quickstart.md` §4

**Checkpoint**: Três modos de visualização com navegação completa.

---

## Phase 5: User Story 3 — Criar e editar pelo calendário (Priority: P3)

**Goal**: Criar tarefa em dia vazio com `due_date` pré-preenchido; editar/concluir tarefa existente; consistência com lista.

**Independent Test**: Criar pelo calendário, editar título, remover vencimento, verificar reflexo na lista (spec US3).

### Testes

- [X] T039 [P] [US3] Criar teste `CalendarTaskPanel.test.tsx` em `frontend/tests/unit/CalendarTaskPanel.test.tsx` (pré-preenche `due_date`, reutiliza TaskForm)
- [X] T040 [P] [US3] Criar teste `CalendarPage.test.tsx` em `frontend/tests/unit/CalendarPage.test.tsx` (abrir painel ao clicar dia vazio e chip existente)

### Frontend

- [X] T041 [US3] Criar `CalendarTaskPanel` em `frontend/src/components/calendar/CalendarTaskPanel.tsx` (wrapper que reutiliza `TaskForm` e `TaskEditForm`)
- [X] T042 [US3] Adicionar prop `initialDueDate` opcional em `frontend/src/components/TaskForm.tsx` (pré-preencher vencimento sem quebrar TasksPage)
- [X] T043 [US3] Conectar clique em célula/dia vazio em `MonthCalendar`/`WeekCalendar`/`DayCalendar` → abrir painel criar com `due_date` do dia
- [X] T044 [US3] Conectar clique em `CalendarTaskChip` → abrir painel editar com tarefa selecionada
- [X] T045 [US3] Implementar ação concluir tarefa no painel/chip via `useCompleteTask` em `CalendarPage.tsx`
- [X] T046 [US3] Invalidar caches `["calendar-tasks", …]` e `["tasks", "pending"]` após criar/editar/concluir em `useCalendarTasks` / mutações

### Integração

- [X] T047 [US3] Validar que tarefa criada no calendário aparece em `TasksPage` após salvar
- [X] T048 [US3] Validar que remover `due_date` na edição remove tarefa do calendário mas mantém na lista
- [X] T049 [US3] Validar fluxo manual US3 conforme `quickstart.md` §5

**Checkpoint**: Ciclo completo criar/editar/concluir no calendário com consistência de dados.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: E2E, regressão, acessibilidade e polish visual.

### Testes

- [X] T050 [P] Criar E2E `frontend/tests/e2e/calendar.spec.ts` — US1 mensal, tarefas por dia, sem tarefa sem prazo
- [X] T051 [P] Estender E2E em `frontend/tests/e2e/calendar.spec.ts` — US2 navegação e troca de modos
- [X] T052 [US3] Estender E2E em `frontend/tests/e2e/calendar.spec.ts` — criar tarefa pelo calendário com vencimento correto
- [X] T053 [P] Executar regressão `frontend/tests/e2e/tasks.spec.ts` (SC-007)
- [X] T054 [P] Executar suite backend: `mvn test` (inclui C0)

### Frontend — UX/A11y

- [X] T055 [P] Adicionar `aria-label` e navegação por teclado em `CalendarToolbar.tsx` e células de `MonthCalendar.tsx`
- [X] T056 [P] Refinar estilos hover/focus e contraste de chips concluídos em `frontend/src/index.css`
- [X] T057 Tratar estado loading/erro em `CalendarPage.tsx` (reutilizar `LoadingState`/`ErrorMessage`)

### Integração

- [X] T058 Validar checklist completo em `specs/003-calendar-view/quickstart.md`
- [X] T059 [P] Confirmar `TasksPage` e demais rotas (Metas, Concluídas) sem regressão visual ou funcional

### Documentação

- [X] T060 Marcar tarefas concluídas neste arquivo e registrar checkpoint final

**Checkpoint**: Evolução calendário pronta para release; SC-001–SC-007 verificáveis.

---

## Dependencies & Execution Order

### Phase Dependencies

| Fase | Depende de | Bloqueia |
|------|------------|----------|
| Phase 1 Setup | — | Phase 2+ |
| Phase 2 C0 (Backend) | Phase 1 | US1 (concluídas no calendário) |
| Phase 3 US1 (P1) | Phase 2 | — (MVP mensal só pendentes possível, mas incompleto) |
| Phase 4 US2 (P2) | US1 estável | — |
| Phase 5 US3 (P3) | US1 + US2 recomendado | — |
| Phase 6 Polish | US1–US3 | Release |

### User Story Dependencies

```text
Setup (Phase 1)
     │
     ▼
C0 Backend filtro concluídas (Phase 2)
     │
     ▼
US1 (P1) Calendário mensal ──► MVP demo
     │
     ▼
US2 (P2) Navegação + semana/dia
     │
     ▼
US3 (P3) Criar/editar pelo calendário
     │
     ▼
Polish (E2E + a11y + regressão)
```

### Within Each User Story

1. Testes unitários (domínio/componentes) → implementação UI → integração manual
2. Backend C0 antes de `useCalendarTasks` com merge de concluídas
3. `TasksPage` **nunca** modificado exceto prop opcional em `TaskForm` (T042)

### Parallel Opportunities

| Grupo | Tarefas paralelas |
|-------|-------------------|
| Setup | T002 ∥ T003 |
| C0 testes | T006 ∥ T007 ∥ T008 |
| C0 backend | T009 → T010 → T011 (sequencial) ∥ T014 |
| US1 testes | T015 ∥ T016 ∥ T017 |
| US1 domínio | T018 ∥ T019 → T020 |
| US1 UI | T021 ∥ T025; depois T022 → T023 → T024 |
| US2 | T028 ∥ T029; T032 ∥ T033 após T031 |
| US3 testes | T039 ∥ T040 |
| Polish | T050 ∥ T053 ∥ T054 ∥ T055 ∥ T056 |

### Parallel Example: User Story 1

```bash
# Domínio em paralelo:
T018 calendar.ts ∥ T019 calendarSort.ts

# UI após hook T020:
T021 CalendarTaskChip ∥ T025 estilos CSS

# Integração final:
T026 quickstart manual ∥ T027 filtro due_date
```

---

## Implementation Strategy

### MVP First (US1 — Calendário mensal)

1. Phase 1: Setup (`date-fns`)
2. Phase 2: C0 backend (filtro concluídas) — **não pular** se concluídas no calendário forem requisito
3. Phase 3: US1 (domínio → hook → MonthCalendar → CalendarPage → rota)
4. **PARAR e VALIDAR**: quickstart §3 + tarefas sem prazo ausentes
5. Demo MVP

### Entrega incremental

| Incremento | Fases | Valor entregue |
|------------|-------|----------------|
| MVP Calendário | 1 + 2 + 3 | Visão mensal com tarefas por vencimento |
| +Navegação | 4 | Dia/semana/mês + "Hoje" |
| +Interação | 5 | Criar/editar/concluir no calendário |
| Release | 6 | E2E, a11y, regressão |

### Estratégia multi-dev

1. Todos: Phase 1 + 2 (backend dev foca C0; frontend dev prepara domínio `calendar.ts`)
2. Após C0: Dev A → US1 hook + API client | Dev B → US1 componentes visuais
3. Após US1: Dev A → US2 navegação | Dev B → US3 painel criar/editar
4. Todos: Phase 6 Polish + E2E

### Reaproveitamento

| Componente | Ação |
|------------|------|
| `GET /tasks?due_*` | Reutilizar sem alteração |
| `TaskForm` / `TaskEditForm` | Reutilizar em `CalendarTaskPanel` |
| `useCreateTask` / `useUpdateTask` / `useCompleteTask` | Reutilizar com invalidação estendida |
| `TaskFilter` (backend) | Reutilizar em concluídas |
| `TasksPage` | **Não alterar** (exceto prop opcional `initialDueDate` em TaskForm) |

---

## Notes

- Total: **60 tarefas** | C0: 9 | US1: 13 | US2: 11 | US3: 11 | Setup+Polish: 16
- Foco em **UI/UX**: ~70% das tarefas são frontend
- `TaskForm.initialDueDate` (T042) é a única alteração prevista em componente compartilhado com lista
- Sem migração Flyway; sem novo endpoint REST
- Commit após cada checkpoint de user story
