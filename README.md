# LifeOS — MVP Inicial

Sistema web para gerenciamento de **tarefas** e **metas**, unificando o trabalho do dia a dia com objetivos de longo prazo.

**Branch:** `001-lifeos-tasks-goals`

Monorepo com backend REST (Java/Spring Boot), frontend SPA (React) e banco PostgreSQL. Interface em português (Brasil).

---

## O que está implementado

### Tarefas (US1 e US2)

- Criar tarefa com título, descrição, prioridade (alta, média, baixa) e data de vencimento opcional
- Listar tarefas pendentes com ordenação determinística: prioridade → vencimento → criação → ID
- Editar título, descrição, prioridade e vencimento
- Marcar tarefa como concluída (sai da lista padrão)
- Visualizar histórico de tarefas concluídas
- Reabrir tarefa concluída (desfazer conclusão)
- Validação de título obrigatório (frontend e backend)
- Vincular tarefa a uma meta na criação ou edição

### Metas (US3)

- Criar e excluir metas (título e descrição)
- Consultar metas com contagem de tarefas vinculadas
- Vincular e desvincular tarefas pendentes a uma meta (uma tarefa por meta)
- Expandir meta para ver tarefas associadas

### Etiquetas, filtros e subtarefas (US4)

- Criar etiquetas reutilizáveis
- Associar etiquetas a tarefas na **edição** (painel inline)
- Filtrar tarefas pendentes por prioridade, intervalo de vencimento, etiqueta e meta
- Criar, concluir e excluir subtarefas de uma tarefa principal (na edição)
- Subtarefas não aparecem na listagem padrão de tarefas (apenas tarefas de topo)

### Interface

Três áreas na navegação principal:

| Área | Conteúdo |
|------|----------|
| **Tarefas** | Formulário de criação, filtros, lista pendente, edição inline |
| **Metas** | CRUD de metas e vínculo com tarefas |
| **Concluídas** | Histórico com edição e reabertura |

Layout responsivo (viewport mínimo 320px).

### API REST

Base: `http://localhost:8080/api/v1`

| Recurso | Operações |
|---------|-----------|
| `/tasks` | Listar pendentes (com filtros), criar, obter, editar, concluir, desfazer conclusão |
| `/tasks/completed` | Listar concluídas |
| `/tasks/{id}/goal` | Vincular / desvincular meta |
| `/tasks/{id}/tags` | Definir etiquetas da tarefa |
| `/tasks/{taskId}/subtasks` | Listar e criar subtarefas |
| `/subtasks/{id}` | Editar e excluir subtarefa |
| `/goals` | CRUD de metas |
| `/goals/{id}/tasks` | Tarefas vinculadas à meta |
| `/tags` | Listar e criar etiquetas |

Contrato OpenAPI: `specs/001-lifeos-tasks-goals/contracts/openapi.yaml`  
Swagger UI (com backend rodando): `http://localhost:8080/swagger-ui.html`

Paginação cursor-based na API (`cursor`, `limit`). O frontend consome a primeira página por padrão.

### Persistência

Schema PostgreSQL versionado via Flyway (`backend/src/main/resources/db/migration/V1__init_schema.sql`):

- `tasks`, `goals`, `tags`, `task_tags`, `subtasks`

### Testes

| Camada | Ferramenta | Escopo |
|--------|------------|--------|
| Backend unitário | JUnit 5 + Mockito | Domínio, casos de uso, filtros |
| Backend integração | Spring Boot Test + Testcontainers | API + PostgreSQL |
| Backend contrato | OpenAPI + MockMvc | Endpoints principais |
| Frontend unitário | Vitest + React Testing Library | Componentes e ordenação |
| E2E | Playwright | Fluxos de tarefas, metas e etiquetas |

---

## O que não está neste MVP

- Autenticação e multiusuário
- Visualização em calendário
- Sugestão de prioridade ou resumo de metas por IA (portas existem no backend como stubs no-op, sem interface)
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
├── backend/          # API Spring Boot
├── frontend/         # SPA React
├── docker-compose.yml
├── specs/001-lifeos-tasks-goals/   # Especificação, plano e contratos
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
| Docker Desktop | Para PostgreSQL e Testcontainers |

### Opção 1 — Docker Compose (stack completo)

Na raiz do repositório:

```powershell
docker compose up --build
```

| Serviço | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| PostgreSQL | localhost:5432 |

### Opção 2 — Desenvolvimento local

**1. PostgreSQL**

```powershell
docker compose up -d postgres
```

Credenciais: banco `lifeos`, usuário `lifeos`, senha `lifeos`.

**2. Backend**

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"   # se necessário no Windows
mvn spring-boot:run
```

**3. Frontend**

```powershell
cd frontend
npm install
copy .env.example .env.local
npm run dev
```

Aplicação: http://localhost:5173

O `.env.example` usa `VITE_API_BASE_URL=/api/v1` com proxy do Vite para o backend em `localhost:8080`.

---

## Testes

**Backend** (requer Docker para Testcontainers):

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

**Frontend — E2E** (requer backend e PostgreSQL em execução):

```powershell
cd frontend
npm run test:e2e
```

---

## Verificação manual rápida

1. Abrir http://localhost:5173
2. Criar tarefa com prioridade **alta** e outra com prioridade **baixa** → a alta aparece primeiro
3. Concluir a tarefa de alta prioridade → some da lista **Tarefas**
4. Abrir **Concluídas** → tarefa aparece no histórico
5. Em **Metas**, criar uma meta e vincular uma tarefa pendente

---

## Documentação da feature

| Artefato | Caminho |
|----------|---------|
| Especificação | `specs/001-lifeos-tasks-goals/spec.md` |
| Plano técnico | `specs/001-lifeos-tasks-goals/plan.md` |
| Guia detalhado | `specs/001-lifeos-tasks-goals/quickstart.md` |
| OpenAPI | `specs/001-lifeos-tasks-goals/contracts/openapi.yaml` |

READMEs específicos: `backend/README.md` e `frontend/README.md`.
