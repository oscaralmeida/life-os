# Research: LifeOS — Visualização em Calendário

**Date**: 2026-06-09 | **Plan**: [plan.md](./plan.md) | **Spec**: [spec.md](./spec.md)

## 1. Biblioteca de calendário vs implementação custom

**Decision**: **date-fns** (v3.x) para manipulação de datas + **componentes React customizados** para layout mensal/semanal/diário.

**Rationale**:
- Spec exige interface moderna, simples e performática (Constituição I).
- Tarefas usam apenas **data** (sem hora) — calendários de eventos com timeline são desnecessários.
- `package.json` atual não inclui biblioteca de calendário; adicionar FullCalendar (~300KB+) ou react-big-calendar aumenta bundle sem benefício proporcional.
- date-fns é tree-shakeable, suporta locale `pt-BR` e `weekStartsOn: 1` (segunda-feira).
- Componentes custom permitem reutilizar tokens CSS existentes (`.task-priority`, `.task-item`) e chips de prioridade.

**Alternatives considered**:
- *@fullcalendar/react*: recurso completo (drag-drop, views), mas drag-drop está fora de escopo e customização visual é pesada.
- *react-big-calendar*: orientado a slots horários; modelo date-only exige adaptação awkward.
- *react-day-picker*: excelente para seleção de dia no `TaskForm`; pode ser reutilizado futuramente no painel de criação, mas grade mensal com múltiplos eventos por célula é mais simples com grid CSS próprio.
- *Calendário 100% custom sem date-fns*: possível, mas propenso a bugs em virada de mês/ano e semana ISO; date-fns reduz risco com dependência mínima.

## 2. Estratégia de carregamento de dados

**Decision**: Duas chamadas paralelas por intervalo visível — `GET /tasks?due_after&due_before` + `GET /tasks/completed?due_after&due_before` — merge no hook `useCalendarTasks`.

**Rationale**:
- Pendentes já suportam filtro por data via `TaskFilter` (001/002).
- Concluídas precisam do mesmo filtro (único gap de backend).
- Evita novo endpoint e reutiliza `TaskEnricher`, paginação e contratos existentes.
- `limit=100` por request cobre mês típico; overflow documentado no quickstart.

**Alternatives considered**:
- *Novo `GET /tasks/calendar` agregado*: menos round-trips, mas novo contrato e use case — rejeitado para baixo impacto no backend.
- *Carregar todas as tarefas e filtrar no cliente*: simples, mas viola performance com 10k registros (Constituição VIII).
- *Apenas pendentes no calendário*: rejeitado — spec exige tarefas concluídas com estilo diferenciado.

## 3. Ajuste mínimo no backend

**Decision**: Estender `ListCompletedTasksUseCase` e `TaskController` com query params `due_before` e `due_after`, reutilizando `TaskFilter.matches()` para critérios de data.

**Rationale**:
- Lógica de inclusão/exclusão por `due_date` já existe e está testada em `TaskFilterTest`.
- `CompletedTaskQuery` espelha `PendingTaskQuery` — padrão consistente.
- Sem migração, sem nova tabela, sem alteração em entidades JPA.

**Alternatives considered**:
- *Filtro apenas no SQL/JPA*: performance marginalmente melhor no MVP; filtro em memória alinha com `ListPendingTasksUseCase` atual — manter consistência.
- *Índice novo em `due_date`*: `idx_tasks_pending_list` já inclui `due_date`; suficiente para MVP.

## 4. Integração UI com fluxos existentes

**Decision**: Nova rota **Calendário** em `App.tsx`; painel lateral/modal reutiliza `TaskForm` e `TaskEditForm` com `due_date` pré-preenchido.

**Rationale**:
- FR-001 exige preservar visão em lista — `TasksPage` intocada.
- Formulários e hooks (`useCreateTask`, `useUpdateTask`, `useCompleteTask`) já validados.
- TanStack Query invalida caches compartilhados após mutação (consistência FR-012).

**Alternatives considered**:
- *Toggle lista/calendário na mesma página*: válido, mas aumenta complexidade de `TasksPage`; rota separada é mais limpa para evolução incremental.
- *Duplicar formulários no calendário*: rejeitado — viola DRY e testabilidade.

## 5. Ordenação intradiária

**Decision**: Função `calendarSort()` em `frontend/src/domain/calendarSort.ts` — prioridade DESC → `created_at` ASC → `id` ASC (spec FR-008).

**Rationale**:
- Diferente de `taskSort` global (que inclui `due_date` como nível 2); no calendário tarefas já estão agrupadas por dia.
- Backend retorna lista global ordenada por `TaskSortOrder`; reordenar dentro do grupo do dia no cliente garante UX correta em células.

## 6. Responsividade

**Decision**: Desktop padrão mensal; viewport &lt; 768px inicia em **semanal**; &lt; 480px inicia em **diário**.

**Rationale**:
- SC-006 exige usabilidade em 320px.
- Grade mensal em mobile é ilegível sem scroll excessivo; spec edge case sugere diário/semanal em mobile.

## 7. Preparação para evoluções futuras

**Decision**: Isolar lógica em `domain/calendar.ts` e `hooks/useCalendarTasks.ts`; contrato API documentado permite endpoint agregado futuro sem refactor de UI.

**Pontos de extensão**:
- Horário em `due_date` → migrar para `due_at` timestamp (data-model futuro).
- Drag-and-drop entre dias → `PATCH` com novo `due_date`.
- Sincronização externa → camada de integração separada (fora de escopo).
