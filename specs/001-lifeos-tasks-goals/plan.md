# Implementation Plan: LifeOS — Gerenciamento de Tarefas e Metas

**Branch**: `001-lifeos-tasks-goals` | **Date**: 2026-06-02 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-lifeos-tasks-goals/spec.md`

## Summary

LifeOS é uma aplicação web modular composta por **backend REST** (API JSON em Java) e **frontend SPA** (React) que se comunicam exclusivamente via HTTP. O backend persiste tarefas, metas, etiquetas e subtarefas em **PostgreSQL**, aplica o algoritmo determinístico de ordenação de quatro níveis e expõe contratos OpenAPI. O frontend consome a API, oferece interface responsiva em português (Brasil) e replica a mesma lógica de ordenação para consistência visual imediata (FR-003a).

Abordagem técnica: monorepo com pastas `backend/` e `frontend/` independentes; Clean Architecture no backend Spring Boot; camadas leves no frontend (API client + domínio compartilhado de ordenação); **PostgreSQL em todos os ambientes** (dev, test, MVP e produção); extensibilidade para IA via portas na camada de aplicação.

## Technical Context

**Language/Version**: Java 21 LTS (backend), TypeScript 5.x (frontend)

**Primary Dependencies**: Spring Boot 3.x, Spring Web, Spring Data JPA, Flyway, springdoc-openapi (backend); React 18, Vite, TanStack Query (frontend)

**Storage**: PostgreSQL 16+ em todos os ambientes — esquema versionado via Flyway (`db/migration/`)

**Testing**: JUnit 5 + Mockito (backend unit); Spring Boot Test + Testcontainers PostgreSQL (integração); springdoc/OpenAPI contract tests; Vitest + React Testing Library (frontend unit); Playwright (E2E)

**Target Platform**: Backend em Linux/container ou Windows dev (JVM); Frontend em navegadores modernos (Chrome, Firefox, Safari, Edge); viewport mínimo 320px

**Project Type**: Web application (backend API + frontend SPA)

**Performance Goals**: Lista padrão ≤ 2 s para até 1.000 pendentes (SC-002); operações CRUD/filtro/conclusão ≤ 5 s com 10.000 tarefas (SC-003); suporte a múltiplas sessões simultâneas sem corrupção de dados (Constituição VIII)

**Constraints**: Separação estrita frontend/backend; domínio sem dependências de Spring/JPA; mensagens e UI em pt-BR; subtarefas apenas um nível de profundidade; tarefa pertence a no máximo uma meta; contrato OpenAPI em `contracts/openapi.yaml` é fonte de verdade da API

**Scale/Scope**: MVP single-tenant (sem autenticação obrigatória); 4 entidades principais + relacionamentos; ~15 endpoints REST; 4 user stories priorizadas (P1–P4)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Reference: `.specify/memory/constitution.md` (LifeOS v1.0.0)

- [x] **I. Simplicidade**: Monorepo com duas apps; Spring Boot convencional; UX focada em lista + formulários; complexidade técnica isolada em camadas
- [x] **II. Testabilidade**: Cenários de aceite mapeados para testes unitários, integração (Testcontainers) e E2E; algoritmo de ordenação testado isoladamente
- [x] **III. REST**: Recursos nomeados (`/tasks`, `/goals`, `/tags`, `/subtasks`); verbos HTTP semânticos; OpenAPI 3.1 em `contracts/openapi.yaml`
- [x] **IV. Extensibilidade**: Portas para IA (`PrioritySuggestionPort`, `GoalProgressSummaryPort`); versionamento `/api/v1/`; repositórios substituíveis
- [x] **V. Clean Architecture**: Domínio puro Java sem anotações Spring; casos de uso na aplicação; adaptadores REST/JPA na infraestrutura
- [x] **VI. IA-ready**: Contratos de extensão documentados em `research.md`; nenhum provedor acoplado nesta entrega (FR-017)
- [x] **VII. Segurança**: MVP sem auth documentado como exceção controlada; CORS restrito; validação Bean Validation; sem dados sensíveis em logs; path para Spring Security + JWT/LGPD
- [x] **VIII. Performance**: Paginação cursor-based; índices PostgreSQL; metas de latência alinhadas à spec; testes de carga planejados para 10k registros

> Revalidação pós-atualização de stack (2026-06-02): todos os gates permanecem atendidos. Exceção de auth documentada na tabela Complexity Tracking.

## Project Structure

### Documentation (this feature)

```text
specs/001-lifeos-tasks-goals/
├── plan.md              # Este arquivo
├── research.md          # Decisões de stack e padrões
├── data-model.md        # Entidades, campos e regras
├── quickstart.md        # Como executar localmente
├── contracts/           # OpenAPI e exemplos
│   └── openapi.yaml
└── tasks.md             # Gerado por /speckit-tasks (não criado aqui)
```

### Source Code (repository root)

```text
backend/
├── pom.xml                              # Maven (ou build.gradle.kts)
├── src/main/java/com/lifeos/
│   ├── domain/                          # Entidades puras, enums, TaskSortOrder, exceções
│   ├── application/                     # Casos de uso, portas (repos, IA), DTOs
│   └── infrastructure/
│       ├── web/                         # @RestController, @ControllerAdvice, CORS
│       ├── persistence/                 # Entidades JPA, repos Spring Data, mappers
│       └── ai/                          # Stubs de extensão IA (no-op no MVP)
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/                    # Flyway: V1__init_schema.sql …
├── src/test/java/
│   ├── unit/
│   ├── integration/
│   └── contract/
└── README.md

frontend/
├── src/
│   ├── domain/                          # Tipos TS, taskSort.ts (espelho do backend)
│   ├── api/                             # Cliente HTTP tipado (OpenAPI-generated ou manual)
│   ├── components/                      # UI reutilizável (TaskList, TaskForm, GoalCard…)
│   ├── pages/                           # Rotas/views (TasksPage, GoalsPage, CompletedPage)
│   ├── hooks/                           # TanStack Query hooks
│   └── App.tsx
├── tests/
│   ├── unit/
│   └── e2e/
├── package.json
├── vite.config.ts
└── README.md

docker-compose.yml                       # PostgreSQL + backend + frontend (dev/MVP)
```

**Structure Decision**: Opção **Web application** — pastas `backend/` e `frontend/` no root do repositório, deployáveis separadamente. Comunicação exclusiva via HTTP JSON (`VITE_API_BASE_URL` → backend). Nenhum código de domínio compartilhado em runtime; algoritmo de ordenação duplicado de forma intencional e verificada por testes de paridade (spec FR-003a).

## Architecture Overview

```text
┌─────────────────┐     HTTP/JSON      ┌──────────────────────────────┐
│    Frontend     │ ◄────────────────► │         Backend              │
│  React + Vite   │   /api/v1/*        │  Spring Web (adaptador REST) │
│  TanStack Query │                    │         │                    │
└─────────────────┘                    │  Application (use cases)     │
                                       │         │                    │
                                       │  Domain (entities, rules)    │
                                       │         │                    │
                                       │  Infrastructure (JPA/Flyway) │
                                       └──────────────┬───────────────┘
                                                      │
                                               ┌──────▼──────┐
                                               │ PostgreSQL  │
                                               │ (todos env) │
                                               └─────────────┘
```

### Camadas do Backend (Clean Architecture)

| Camada | Responsabilidade | Exemplos |
|--------|------------------|----------|
| **domain** | Regras puras, entidades, ordenação | `Task`, `Goal`, `TaskSortOrder.compare()` |
| **application** | Orquestração, portas | `CreateTaskUseCase`, `ListPendingTasksUseCase`, `TaskRepository` (interface) |
| **infrastructure** | Detalhes técnicos | `TaskController`, `JpaTaskRepository`, mappers MapStruct/manual |

Dependências fluem **para dentro**: infrastructure → application → domain.

**Mapeamento Spring Boot ↔ Clean Architecture**:
- Controllers REST ficam em `infrastructure.web` e delegam a casos de uso.
- Entidades JPA (`*Entity`) ficam em `infrastructure.persistence`; mappers convertem ↔ entidades de domínio.
- Injeção via `@Configuration` + beans explícitos (domínio não usa `@Service`/`@Autowired`).

### Integração Frontend ↔ Backend

1. Frontend chama endpoints REST documentados em [contracts/openapi.yaml](./contracts/openapi.yaml).
2. Listagens pendentes: backend retorna já ordenado; query params para filtros e paginação.
3. Frontend aplica `taskSort()` localmente após mutações otimistas para manter paridade (FR-003a).
4. Erros de validação: HTTP 422 com corpo `{ "detail": [...] }` conforme contrato OpenAPI; `@ControllerAdvice` normaliza respostas Bean Validation para o formato esperado pelo frontend.

## REST API Summary

Base URL: `/api/v1` — **inalterado** em relação ao plano anterior.

| Recurso | Métodos | Descrição |
|---------|---------|-----------|
| `/tasks` | GET, POST | Listar pendentes (ordenados) / criar tarefa |
| `/tasks/completed` | GET | Histórico de concluídas |
| `/tasks/{id}` | GET, PATCH, DELETE | Detalhe, editar, excluir |
| `/tasks/{id}/complete` | PATCH | Marcar concluída |
| `/tasks/{id}/uncomplete` | PATCH | Reabrir tarefa |
| `/tasks/{id}/goal` | PUT, DELETE | Vincular/desvincular meta |
| `/tasks/{id}/subtasks` | GET, POST | Subtarefas da tarefa principal |
| `/subtasks/{id}` | PATCH, DELETE | Editar/concluir/excluir subtarefa |
| `/goals` | GET, POST | Listar/criar metas |
| `/goals/{id}` | GET, PATCH, DELETE | Detalhe, editar, excluir (desvincula tarefas) |
| `/goals/{id}/tasks` | GET | Tarefas vinculadas à meta |
| `/tags` | GET, POST | Listar/criar etiquetas |
| `/tasks/{id}/tags` | PUT | Substituir conjunto de tags da tarefa |

Detalhes completos: [contracts/openapi.yaml](./contracts/openapi.yaml)

### Query params — GET `/tasks`

| Param | Tipo | Descrição |
|-------|------|-----------|
| `priority` | enum[] | Filtrar por prioridade |
| `due_before` | date | Vencimento até (inclusive) |
| `due_after` | date | Vencimento a partir de |
| `tag_id` | uuid[] | Filtrar por etiquetas (AND) |
| `goal_id` | uuid | Filtrar por meta |
| `cursor` | string | Paginação cursor-based |
| `limit` | int | Tamanho da página (default 50, max 100) |

## Data Model Summary

Ver [data-model.md](./data-model.md) para campos, validações, tipos PostgreSQL e diagrama ER.

Entidades principais: **Task**, **Goal**, **Tag**, **Subtask** (+ tabelas de junção `task_tags`).

## Implementation Phases (referência para /speckit-tasks)

| Fase | Escopo | User Story |
|------|--------|------------|
| **M1** | Setup monorepo, PostgreSQL + Flyway, domínio, ordenação, CRUD tarefas, listagem padrão | US1 (P1) |
| **M2** | Vencimento, edição, visão concluídas | US2 (P2) |
| **M3** | Metas e vínculo tarefa↔meta | US3 (P3) |
| **M4** | Tags, filtros, subtarefas | US4 (P4) |
| **M5** | E2E, performance 10k, polish UI responsivo | SC-001–SC-006 |

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| MVP sem autenticação (Princípio VII) | Spec assume usuário único/ambiente controlado; foco em domínio de tarefas | Auth completa desde o dia 1 adia entrega de valor (P1) e exige infra de contas antes do núcleo funcional |
| Algoritmo de ordenação duplicado backend+frontend | FR-003a exige paridade determinística; UX otimista no cliente | Confiar só no servidor degrada percepção de instantaneidade (SC-002) e dificulta testes visuais offline |
| Clean Architecture (3 camadas) vs CRUD Spring direto | Constituição V + extensibilidade IA (FR-017) | `@RestController` → `@Repository` acopla regras a JPA e dificulta testes unitários puros |
| PostgreSQL obrigatório no MVP | Requisito explícito; paridade dev/prod; suporte a concorrência (Constituição VIII) | SQLite simplifica setup local mas diverge de produção e limita índices parciais PostgreSQL |

## Generated Artifacts

| Artifact | Path | Status |
|----------|------|--------|
| Research | [research.md](./research.md) | ✅ Atualizado |
| Data Model | [data-model.md](./data-model.md) | ✅ Atualizado |
| API Contract | [contracts/openapi.yaml](./contracts/openapi.yaml) | ✅ Preservado |
| Quickstart | [quickstart.md](./quickstart.md) | ✅ Atualizado |
