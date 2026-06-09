# Implementation Plan: LifeOS — Visualização em Calendário

**Branch**: `003-calendar-view` | **Date**: 2026-06-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/003-calendar-view/spec.md`

## Summary

Esta evolução adiciona uma **visualização em calendário** (diário, semanal e mensal) ao LifeOS, modernizando a interface sem alterar a visão em lista nem o comportamento das funcionalidades existentes. A entrega é **predominantemente frontend**: componentes React, navegação temporal e integração com hooks/API já existentes.

Abordagem técnica: **date-fns** para cálculos de período (mês/semana/dia, locale pt-BR, segunda-feira como início da semana) + **componentes de calendário customizados** alinhados ao design system atual — sem bibliotecas pesadas de calendário. Dados via `GET /tasks` e `GET /tasks/completed` com filtros `due_after` / `due_before` (pendentes já suportam; concluídas recebem extensão mínima no backend).

## Technical Context

**Language/Version**: Java 21 LTS (backend), TypeScript 5.x (frontend)

**Primary Dependencies**: Spring Boot 3.x (backend — ajustes pontuais); React 18, Vite, TanStack Query (frontend); **date-fns** (novo — apenas frontend)

**Storage**: PostgreSQL 16+ — campo `tasks.due_date` já existente; **sem migração Flyway**

**Testing**: JUnit 5 + Mockito (backend unit para filtro em concluídas); Vitest + RTL (frontend unit); Playwright E2E (calendário + regressão lista)

**Target Platform**: Navegadores modernos; viewport mínimo 320px; mobile prioriza visão diária/semanal

**Project Type**: Web application — evolução incremental no monorepo existente

**Performance Goals**: Alternância de visão ≤ 1 s percebido (SC-003); carregamento de mês com até 200 tarefas datadas ≤ 2 s; sem carregar todas as tarefas do sistema — apenas intervalo visível

**Constraints**:
- **Baixo impacto no backend**: reutilizar `TaskFilter` e `ListPendingTasksUseCase`; estender apenas `GET /tasks/completed` com filtros de data
- Apenas tarefas **com** `due_date` no calendário (FR-004); filtro client-side como rede de segurança
- Apenas tarefas **top-level** (API já filtra subtarefas)
- Lista padrão, metas, tags, subtarefas e sugestão **inalterados**
- Sem sincronização externa nem notificações (fora de escopo spec)

**Scale/Scope**: 3 user stories (P1–P3); 1 dependência frontend nova; ~8–12 arquivos frontend novos; 2–4 arquivos backend alterados

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Reference: `.specify/memory/constitution.md` (LifeOS v1.0.0)

- [x] **I. Simplicidade**: Calendário custom leve (date-fns + CSS grid); sem FullCalendar/react-big-calendar; nova rota/aba sem reescrever TasksPage
- [x] **II. Testabilidade**: US1–US3 mapeadas para testes unitários (agrupamento por data, navegação) e E2E Playwright
- [x] **III. REST**: Reutiliza `GET /tasks` e estende `GET /tasks/completed` com query params existentes no domínio (`due_before`, `due_after`)
- [x] **IV. Extensibilidade**: `CalendarPage` isolada; hooks reutilizáveis; endpoint de calendário futuro possível sem quebrar lista
- [x] **V. Clean Architecture**: Filtro de data permanece em `TaskFilter` (domínio); use case de concluídas estendido na aplicação
- [x] **VI. IA-ready**: Sem impacto; sugestão/priorização permanecem nas visões existentes
- [x] **VII. Segurança**: Sem novos endpoints sensíveis; mesmos contratos de validação
- [x] **VIII. Performance**: Consultas por intervalo de datas; limite de paginação respeitado (`limit` até 100 por request); merge client-side apenas do intervalo visível

> Revalidação pós-design: todos os gates atendidos.

## Project Structure

### Documentation (this feature)

```text
specs/003-calendar-view/
├── plan.md              # Este arquivo
├── research.md          # Decisão biblioteca vs custom
├── data-model.md        # Consultas por due_date (sem schema novo)
├── quickstart.md        # Validação local
├── contracts/
│   └── api-calendar.md  # Delta API para calendário
└── tasks.md             # Gerado por /speckit-tasks
```

### Source Code (alterações previstas)

```text
backend/  (ajustes mínimos)
├── src/main/java/com/lifeos/
│   ├── application/usecases/ListCompletedTasksUseCase.java   # +filtro due_date
│   ├── application/usecases/CompletedTaskQuery.java          # novo (espelho PendingTaskQuery)
│   └── infrastructure/web/TaskController.java                # +params em GET /completed
└── src/test/java/com/lifeos/
    ├── unit/CompletedTaskFilterTest.java                     # novo
    └── integration/CalendarTasksIntegrationTest.java         # novo

frontend/  (foco principal)
├── package.json                                            # +date-fns
├── src/
│   ├── domain/
│   │   ├── calendar.ts                                     # períodos, locale pt-BR
│   │   └── calendarSort.ts                                 # ordenação intradiária
│   ├── api/tasks.ts                                        # listCompletedTasks(filters)
│   ├── hooks/useCalendarTasks.ts                           # fetch intervalo visível
│   ├── components/calendar/
│   │   ├── CalendarToolbar.tsx                             # nav + modos + "Hoje"
│   │   ├── MonthCalendar.tsx
│   │   ├── WeekCalendar.tsx
│   │   ├── DayCalendar.tsx
│   │   ├── CalendarTaskChip.tsx                            # chip com prioridade/estado
│   │   └── CalendarTaskPanel.tsx                           # criar/editar modal/inline
│   ├── pages/CalendarPage.tsx
│   └── App.tsx                                             # rota "Calendário"
└── tests/
    ├── unit/calendar*.test.ts
    └── e2e/calendar.spec.ts
```

**Structure Decision**: Nova página `CalendarPage` com rota na navegação principal; `TasksPage` permanece inalterada (FR-001). Componentes de formulário existentes (`TaskForm`, `TaskEditForm`) reutilizados no painel de criação/edição do calendário.

## Architecture Overview

```text
┌─────────────────────────────────────────────────────────────┐
│                     CalendarPage (React)                     │
│  CalendarToolbar → Month | Week | Day view                  │
│       │                                                      │
│       ▼                                                      │
│  useCalendarTasks({ due_after, due_before })                │
│       │                    │                                 │
│       ▼                    ▼                                 │
│  GET /tasks?due_*     GET /tasks/completed?due_*  (novo)    │
└──────────────────────────────┬──────────────────────────────┘
                               │ HTTP/JSON
                               ▼
┌─────────────────────────────────────────────────────────────┐
│              TaskController (Spring Boot)                    │
│  ListPendingTasksUseCase (já filtra due_*)                  │
│  ListCompletedTasksUseCase (+ filtro due_* nesta evolução)  │
└──────────────────────────────┬──────────────────────────────┘
                               ▼
                         PostgreSQL tasks.due_date
```

### Fluxo de dados por período visível

| Modo | Intervalo `due_after` / `due_before` | Fontes |
|------|----------------------------------------|--------|
| Mensal | primeiro dia do mês → último dia | pending + completed |
| Semanal | segunda → domingo da semana | pending + completed |
| Diário | dia D → dia D | pending + completed |

**Merge no cliente**: unir listas, descartar `due_date == null`, agrupar por `YYYY-MM-DD`, ordenar intradiária via `calendarSort.ts`.

**Mutations**: `createTask`, `updateTask`, `completeTask` — hooks existentes; invalidar `["calendar-tasks", range]` e `["tasks", "pending"]`.

## Estratégia do calendário (biblioteca vs custom)

Ver [research.md](./research.md) — decisão: **date-fns + componentes custom**.

| Opção | Prós | Contras | Decisão |
|-------|------|---------|---------|
| FullCalendar / react-big-calendar | Rápido para protótipo | Bundle grande, estilo difícil de alinhar, overkill para date-only | Rejeitado |
| react-day-picker | Bom para mês | Semanal/diário ainda custom | Parcial |
| **date-fns + custom** | Leve, controle total, pt-BR, responsivo | Mais código inicial | **Escolhido** |

## REST API — Escopo da evolução

| Recurso | Alteração | Descrição |
|---------|-----------|-----------|
| `GET /tasks` | **Reutilizado** | Já aceita `due_before`, `due_after`; retorna pendentes top-level |
| `GET /tasks/completed` | **Estendido** | Adicionar `due_before`, `due_after` (espelhar pendentes) |
| `POST /tasks`, `PATCH /tasks/{id}`, etc. | **Reutilizado** | Criar/editar/concluir a partir do calendário |

Detalhes: [contracts/api-calendar.md](./contracts/api-calendar.md)

**Sem novo endpoint** `/tasks/calendar` no MVP — dois GETs com mesmo filtro são suficientes e reutilizam 100% da lógica `TaskFilter`.

## Impacto no baseline

| Área | Impacto |
|------|---------|
| `TasksPage` / lista | Nenhum — rota separada |
| `GET /tasks` sem filtros | Nenhum |
| Ordenação global `TaskSortOrder` | Nenhum |
| Schema PostgreSQL | Nenhum |
| OpenAPI | Documentar params em `/tasks/completed` |

## Implementation Phases (referência para /speckit-tasks)

| Fase | Escopo | User Story |
|------|--------|------------|
| **C0** | Backend: filtro `due_*` em concluídas + testes | Pré-requisito |
| **C1** | Visão mensal + agrupamento + chips | US1 (P1) 🎯 MVP |
| **C2** | Navegação períodos + semanal/diário + "Hoje" | US2 (P2) |
| **C3** | Criar/editar/concluir pelo calendário | US3 (P3) |
| **C4** | Polish: responsivo, E2E, regressão SC-007 | — |

### Estado atual vs. trabalho

| Componente | Estado | Trabalho |
|------------|--------|----------|
| `tasks.due_date` no schema | ✅ | Nenhum |
| `GET /tasks` + `due_before`/`due_after` | ✅ | Reutilizar |
| `GET /tasks/completed` + filtros data | ❌ | Implementar (C0) |
| Frontend calendário | ❌ | Implementar (C1–C3) |
| `date-fns` | ❌ | Adicionar dependência |
| Navegação "Calendário" em App | ❌ | Adicionar rota |

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Nenhuma | — | — |

## Generated Artifacts

| Artifact | Path | Status |
|----------|------|--------|
| Research | [research.md](./research.md) | ✅ Gerado |
| Data Model | [data-model.md](./data-model.md) | ✅ Gerado |
| API Contract | [contracts/api-calendar.md](./contracts/api-calendar.md) | ✅ Gerado |
| Quickstart | [quickstart.md](./quickstart.md) | ✅ Gerado |
