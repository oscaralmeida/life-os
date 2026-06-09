# LifeOS — MVP + Evolução 1 (Organização)

Sistema web para gerenciamento de **tarefas** e **metas**, com capacidades avançadas de **organização** de tarefas.

**Branch:** `002-task-organization`

Monorepo com backend REST (Java/Spring Boot), frontend SPA (React) e banco PostgreSQL. Interface em português (Brasil).

Esta branch contém o **MVP inicial** (`001-lifeos-tasks-goals`) mais a **Evolução 1 — Organização Avançada de Tarefas** (`002-task-organization`).

---

## Evolução 1 — O que foi adicionado

A evolução amplia a organização **sem alterar** o comportamento de criar, listar e concluir tarefas principais.

### US1 — Prazo de vencimento (P1)

- Campo **Vencimento** (`due_date`) na criação e edição de tarefas
- Exibição do prazo na lista (`Vence em DD/MM/AAAA`)
- Ordenação na lista padrão: dentro da mesma prioridade, tarefas com vencimento aparecem antes das sem prazo; entre as com prazo, da data mais próxima para a mais distante
- Remoção do vencimento na edição (campo vazio → tarefa reposicionada como sem prazo)

### US2 — Etiquetas (P2)

- **Seleção de etiquetas na criação** de tarefa (`TagSelector` no formulário)
- Criação de etiquetas novas na criação ou na edição
- Associação persistida via `PUT /tasks/{id}/tags` após criar a tarefa
- Exibição de etiquetas como chips na lista de tarefas
- Edição de etiquetas **inline** ao editar uma tarefa (sem painel separado)

### US3 — Subtarefas (P3)

- Criação, conclusão e exclusão de subtarefas no fluxo de **edição inline** da tarefa principal
- Subtarefas **não aparecem** na listagem principal de tarefas pendentes
- Resumo de progresso na lista: `Subtarefas: X/Y`
- Concluir subtarefa não conclui a tarefa principal automaticamente

### Melhorias de UX nesta evolução

| Antes (MVP) | Nesta branch |
|-------------|--------------|
| Etiquetas apenas na edição (painel separado) | Etiquetas na **criação** e edição **inline** |
| Subtarefas em painel separado na edição | Subtarefas **inline** junto ao formulário de edição |
| Criação síncrona simples | Criação com associação de tags após `POST /tasks` |

### Testes adicionados na evolução

| Tipo | Arquivos |
|------|----------|
| Backend unitário | `CreateTagUseCaseTest`, `SetTaskTagsUseCaseTest`, `CreateSubtaskUseCaseTest`, `UpdateSubtaskUseCaseTest` |
| Frontend unitário | `TagSelector.test.tsx`, `TaskItem.test.tsx`, cenários de vencimento em `TaskForm.test.tsx` e `TaskEditForm.test.tsx` |
| E2E | `evolution-organization.spec.ts` (US1–US3 + regressão SC-004) |

---

## Funcionalidades do projeto (estado completo da branch)

### Tarefas

- Criar, editar, listar pendentes e concluir tarefas principais
- Prioridade (alta, média, baixa) e ordenação determinística de quatro níveis
- Data de vencimento opcional com impacto na ordenação
- Etiquetas na criação e edição
- Subtarefas na edição, com resumo na lista
- Histórico de concluídas com reabertura e edição
- Vincular tarefa a meta na criação ou edição
- Validação de título obrigatório

### Filtros (herdado do MVP)

Filtrar tarefas pendentes por:

- Prioridade
- Intervalo de vencimento (`due_after` / `due_before`)
- Etiqueta
- Meta

### Metas (herdado do MVP)

- Criar e excluir metas
- Vincular/desvincular tarefas pendentes
- Consultar tarefas associadas a uma meta

### Interface

| Área | Conteúdo |
|------|----------|
| **Tarefas** | Formulário (com etiquetas), filtros, lista pendente, edição inline com tags e subtarefas |
| **Metas** | CRUD de metas e vínculo com tarefas |
| **Concluídas** | Histórico com edição e reabertura |

---

## API REST

Base: `http://localhost:8080/api/v1`

### Endpoints relevantes à Evolução 1

| Método | Recurso | Uso na evolução |
|--------|---------|-----------------|
| `POST` | `/tasks` | Criar tarefa; campo opcional `due_date` |
| `PATCH` | `/tasks/{id}` | Editar tarefa; `due_date` pode ser `null` |
| `GET` | `/tasks` | Lista pendentes com `due_date`, `tags`, `subtask_summary` |
| `PUT` | `/tasks/{id}/tags` | Associar etiquetas após criar/editar |
| `GET/POST` | `/tasks/{taskId}/subtasks` | Listar e criar subtarefas |
| `PATCH/DELETE` | `/subtasks/{id}` | Concluir/editar/excluir subtarefa |
| `GET/POST` | `/tags` | Listar e criar etiquetas |

Demais endpoints (metas, conclusão, filtros): ver OpenAPI completo.

**Contratos:**

- OpenAPI canônico: `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`
- Delta da evolução: `specs/002-task-organization/contracts/api-evolution.md`

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Persistência

Schema único via Flyway (`V1__init_schema.sql`) — **sem migração adicional** nesta evolução:

- `tasks.due_date`
- `tags`, `task_tags`
- `subtasks`

---

## O que não está nesta branch

- Autenticação e multiusuário
- Visualização em calendário
- Sugestão de prioridade ou resumo de metas por IA (stubs no-op no backend, sem interface)
- Notificações e sincronização externa

---

## Stack

| Camada | Tecnologias |
|--------|-------------|
| Backend | Java 21, Spring Boot 3.4, Spring Data JPA, Flyway, springdoc-openapi |
| Frontend | React 18, TypeScript 5, Vite 6, TanStack Query |
| Banco | PostgreSQL 16 |
| Infra local | Docker Compose |

---

## Estrutura do repositório

```text
life-os/
├── backend/                              # API Spring Boot
├── frontend/                             # SPA React
├── docker-compose.yml
├── specs/
│   ├── 001-lifeos-tasks-goals/           # MVP — spec, plano, OpenAPI
│   └── 002-task-organization/            # Evolução 1 — spec, plano, contratos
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
| PostgreSQL | localhost:5432 |

### Opção 2 — Desenvolvimento local

**PostgreSQL:**

```powershell
docker compose up -d postgres
```

Credenciais: banco `lifeos`, usuário `lifeos`, senha `lifeos`.

**Backend:**

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn spring-boot:run
```

**Frontend:**

```powershell
cd frontend
npm install
copy .env.example .env.local
npm run dev
```

Aplicação: http://localhost:5173

---

## Testes

**Backend** (JDK 21 + Docker):

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn test
```

**Frontend — unitários:**

```powershell
cd frontend
npm test
```

**Frontend — E2E** (backend e PostgreSQL em execução):

```powershell
cd frontend
npm run test:e2e
```

Cenários da evolução: `frontend/tests/e2e/evolution-organization.spec.ts`

---

## Verificação manual — Evolução 1

1. **Vencimento:** criar duas tarefas com mesma prioridade e datas diferentes → a mais próxima aparece primeiro; tarefa sem prazo aparece depois
2. **Etiquetas na criação:** criar etiqueta no formulário de nova tarefa → salvar → chip visível na lista
3. **Subtarefas:** editar tarefa → adicionar subtarefa → fechar edição → subtarefa não aparece na lista principal; resumo `Subtarefas: 0/1` visível
4. **Regressão:** criar e concluir tarefa simples (sem prazo/tag/subtarefa) → fluxo baseline inalterado

---

## Documentação

| Artefato | Caminho |
|----------|---------|
| Spec Evolução 1 | `specs/002-task-organization/spec.md` |
| Plano técnico | `specs/002-task-organization/plan.md` |
| Guia de validação | `specs/002-task-organization/quickstart.md` |
| Contrato API (delta) | `specs/002-task-organization/contracts/api-evolution.md` |
| Spec MVP | `specs/001-lifeos-tasks-goals/spec.md` |
| OpenAPI | `specs/001-lifeos-tasks-goals/contracts/openapi.yaml` |

READMEs por camada: `backend/README.md` e `frontend/README.md`.
