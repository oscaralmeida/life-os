# LifeOS — MVP + Evoluções 1 e 2 (UX / Calendário)

Sistema web para gerenciamento de **tarefas** e **metas**, com organização avançada e **visualização em calendário**.

**Branch:** `003-calendar-view`

Monorepo com backend REST (Java/Spring Boot), frontend SPA (React) e banco PostgreSQL. Interface em português (Brasil).

Esta branch contém:

| Entrega | Branch de origem |
|---------|------------------|
| MVP inicial | `001-lifeos-tasks-goals` |
| Evolução 1 — Organização | `002-task-organization` |
| **Evolução 2 — UX + experiência do usuário** | `003-calendar-view` |

---

## Evolução 2 — O que foi adicionado

Modernização da interface com **visualização em calendário**, sem alterar o comportamento da lista padrão, metas, etiquetas ou subtarefas.

### US1 — Calendário mensal (P1)

- Nova área **Calendário** na navegação principal
- Grade mensal (segunda a domingo) com tarefas posicionadas por `due_date`
- Apenas tarefas **com** data de vencimento aparecem no calendário
- Tarefas pendentes e concluídas no mesmo intervalo (merge no cliente)
- Chips por prioridade; concluídas com estilo atenuado e texto riscado
- Ordenação intradiária: prioridade → criação → ID
- Overflow no mês: até 3 tarefas visíveis por dia + indicador `+N tarefas`
- Destaque visual do dia atual

### US2 — Navegação temporal (P2)

- Toolbar com navegação ◀ ▶ entre períodos
- Três modos: **Dia**, **Semana** e **Mês**
- Botão **Hoje** para retornar ao período corrente
- Labels de período em pt-BR (`date-fns`)
- Responsividade: viewport &lt; 768px inicia em **Semana**; &lt; 480px inicia em **Dia**
- Na visão semanal, clique no cabeçalho do dia abre a visão diária

### US3 — Criar e editar pelo calendário (P3)

- Clique em dia vazio → painel modal com `due_date` pré-preenchido (`TaskForm.initialDueDate`)
- Clique em tarefa → painel de edição reutilizando `TaskEditForm`
- Concluir tarefa pendente diretamente no painel de edição
- Alterações refletem na lista **Tarefas** e no calendário (invalidação TanStack Query)
- Remover vencimento na edição → tarefa some do calendário, permanece na lista

### Backend (ajuste mínimo — C0)

Única alteração de API nesta evolução:

| Alteração | Descrição |
|-----------|-----------|
| `GET /tasks/completed` | Novos parâmetros `due_after` e `due_before` (mesma semântica de `GET /tasks`) |

Sem migração Flyway, sem novo endpoint `/calendar`. Dados via `GET /tasks` + `GET /tasks/completed` com filtro de intervalo.

### Componentes e módulos novos (frontend)

```text
frontend/src/
├── domain/calendar.ts          # períodos, locale pt-BR, navegação
├── domain/calendarSort.ts      # agrupamento e ordenação intradiária
├── hooks/useCalendarTasks.ts   # fetch paralelo pending + completed
├── pages/CalendarPage.tsx
└── components/calendar/
    ├── CalendarToolbar.tsx
    ├── MonthCalendar.tsx
    ├── WeekCalendar.tsx
    ├── DayCalendar.tsx
    ├── CalendarTaskChip.tsx
    └── CalendarTaskPanel.tsx
```

Dependência nova: `date-fns` (cálculos de data; calendário customizado com CSS Grid — sem biblioteca de calendário pesada).

### Testes adicionados na evolução

| Tipo | Arquivos |
|------|----------|
| Backend unitário | `CompletedTaskFilterTest` |
| Backend integração | `CalendarTasksIntegrationTest` |
| Backend contrato | `CalendarCompletedContractTest` |
| Frontend unitário | `calendar.test.ts`, `calendarSort.test.ts`, `CalendarToolbar.test.tsx`, `CalendarTaskChip.test.tsx`, `CalendarTaskPanel.test.tsx`, `CalendarPage.test.tsx` |
| E2E | `calendar.spec.ts` (US1–US3) |

### Alterações pontuais em código existente

| Arquivo | Mudança |
|---------|---------|
| `App.tsx` | Rota **Calendário**; layout ampliado (`app--calendar`) |
| `TaskForm.tsx` | Prop opcional `initialDueDate` (usada pelo calendário; lista inalterada) |
| `useTasks.ts` | Invalidação de cache `calendar-tasks` após mutações |
| `api/tasks.ts` | `listCompletedTasks` aceita filtros de data e `limit` |
| `openapi.yaml` | Params `due_before`/`due_after` em `/tasks/completed` |

**Não alterado:** `TasksPage`, regras de ordenação da lista, fluxos de metas, etiquetas e subtarefas.

---

## Funcionalidades do projeto (estado completo da branch)

### Tarefas e organização (Evolução 1 + MVP)

- Criar, editar, listar, concluir e reabrir tarefas
- Vencimento opcional com ordenação na lista
- Etiquetas na criação e edição inline
- Subtarefas na edição com resumo `Subtarefas: X/Y`
- Filtros por prioridade, prazo, etiqueta e meta
- Metas com vínculo de tarefas

### Calendário (Evolução 2)

- Visões mensal, semanal e diária
- Navegação entre períodos e botão Hoje
- Criar, editar e concluir tarefas pelo calendário
- Apenas tarefas com `due_date`; subtarefas excluídas

### Interface

| Área | Conteúdo |
|------|----------|
| **Tarefas** | Lista, filtros, criação com etiquetas, edição inline |
| **Calendário** | Grade temporal, toolbar, painel criar/editar |
| **Metas** | CRUD e vínculo com tarefas |
| **Concluídas** | Histórico com edição e reabertura |

---

## API REST

Base: `http://localhost:8080/api/v1`

### Endpoints usados pelo calendário

```http
GET /tasks?due_after=2026-06-01&due_before=2026-06-30&limit=100
GET /tasks/completed?due_after=2026-06-01&due_before=2026-06-30&limit=100
POST /tasks
PATCH /tasks/{id}
PATCH /tasks/{id}/complete
```

**Contratos:**

- OpenAPI canônico: `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`
- Delta do calendário: `specs/003-calendar-view/contracts/api-calendar.md`
- Organização (ev. 1): `specs/002-task-organization/contracts/api-evolution.md`

Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## O que não está nesta branch

- Autenticação e multiusuário
- Sugestão de prioridade ou resumo de metas por IA (stubs no-op, sem interface)
- Notificações e sincronização externa (Google Calendar, etc.)
- Horário intradiário no calendário (modelo date-only; sem agenda por hora)
- Etiquetas e subtarefas no painel do calendário (apenas campos já suportados em `TaskForm`/`TaskEditForm`)

---

## Stack

| Camada | Tecnologias |
|--------|-------------|
| Backend | Java 21, Spring Boot 3.4, Spring Data JPA, Flyway |
| Frontend | React 18, TypeScript 5, Vite 6, TanStack Query, **date-fns** |
| Banco | PostgreSQL 16 |
| Infra local | Docker Compose |

---

## Estrutura do repositório

```text
life-os/
├── backend/
├── frontend/
├── docker-compose.yml
├── specs/
│   ├── 001-lifeos-tasks-goals/
│   ├── 002-task-organization/
│   └── 003-calendar-view/          # Evolução 2 — spec, plano, contratos
└── README.md
```

---

## Como executar

### Pré-requisitos

| Ferramenta | Versão |
|------------|--------|
| JDK | 21+ |
| Maven | 3.9+ |
| Node.js | 20+ |
| Docker Desktop | PostgreSQL e Testcontainers |

### Opção 1 — Docker Compose

```powershell
docker compose up --build
```

| Serviço | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |

### Opção 2 — Desenvolvimento local

```powershell
docker compose up -d postgres

cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn spring-boot:run

cd frontend
npm install
copy .env.example .env.local
npm run dev
```

Aplicação: http://localhost:5173 → abrir **Calendário** na navegação.

---

## Testes

**Backend** (JDK 21):

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn test -Dtest=CalendarTasksIntegrationTest,CompletedTaskFilterTest,CalendarCompletedContractTest
```

**Frontend — unitários:**

```powershell
cd frontend
npm test
```

**Frontend — E2E** (backend + PostgreSQL em execução):

```powershell
cd frontend
npm run test:e2e
```

Cenários do calendário: `frontend/tests/e2e/calendar.spec.ts`

---

## Verificação manual — Evolução 2

1. **Mensal:** criar tarefas com vencimento em dias diferentes → aparecem nos dias corretos; tarefa sem prazo não aparece
2. **Concluídas:** concluir tarefa com prazo → no calendário aparece atenuada/riscada
3. **Navegação:** alternar Dia/Semana/Mês, avançar período, clicar **Hoje**
4. **Criar:** clicar dia vazio → vencimento pré-preenchido → salvar → tarefa no dia e na lista **Tarefas**
5. **Regressão:** fluxo criar/concluir na lista **Tarefas** permanece igual (`tasks.spec.ts`, `evolution-organization.spec.ts`)

---

## Documentação

| Artefato | Caminho |
|----------|---------|
| Spec Evolução 2 | `specs/003-calendar-view/spec.md` |
| Plano técnico | `specs/003-calendar-view/plan.md` |
| Guia de validação | `specs/003-calendar-view/quickstart.md` |
| Contrato API (calendário) | `specs/003-calendar-view/contracts/api-calendar.md` |
| Spec Organização (ev. 1) | `specs/002-task-organization/spec.md` |
| Spec MVP | `specs/001-lifeos-tasks-goals/spec.md` |
| OpenAPI | `specs/001-lifeos-tasks-goals/contracts/openapi.yaml` |

READMEs por camada: `backend/README.md` e `frontend/README.md`.
