# Quickstart: LifeOS — Evolução 1 (Organização de Tarefas)

**Date**: 2026-06-09 | **Plan**: [plan.md](./plan.md)

Guia para validar localmente as funcionalidades de **vencimento**, **etiquetas** e **subtarefas** após a implementação.

## Pré-requisitos

| Ferramenta | Versão mínima |
|------------|---------------|
| Java (JDK) | 21+ |
| Maven | 3.9+ |
| Node.js | 20+ |
| Docker Desktop | latest (PostgreSQL) |

> **Nota Windows**: garantir `JAVA_HOME` apontando para JDK 21+. O Maven com JDK 8 falha nos testes (class file version 65.0).

## 1. Subir PostgreSQL

Na raiz do repositório:

```bash
docker compose up -d postgres
```

| Variável | Valor |
|----------|-------|
| Host | `localhost:5432` |
| Database | `lifeos` |
| User / Password | `lifeos` / `lifeos` |

## 2. Backend

```bash
cd backend
mvn spring-boot:run
```

API disponível em `http://localhost:8080/api/v1`.

Flyway aplica `V1__init_schema.sql` automaticamente (inclui `due_date`, `tags`, `subtasks`).

## 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

SPA em `http://localhost:5173` com `VITE_API_BASE_URL=http://localhost:8080/api/v1`.

## 4. Validação manual — Evolução 1

### 4.1 Vencimento (US1 — P1)

1. Criar tarefa A com prioridade **média** e vencimento **10/06/2026**.
2. Criar tarefa B com prioridade **média** e vencimento **15/06/2026**.
3. Criar tarefa C com prioridade **média** **sem** vencimento.
4. Verificar ordem na lista: **A → B → C**.
5. Editar C adicionando vencimento **05/06/2026** → C deve subir para primeira posição (entre médias).
6. Concluir uma tarefa → confirmar que some da lista padrão (baseline).

### 4.2 Etiquetas (US2 — P2)

1. Criar tarefa e, na criação ou edição, adicionar etiqueta **estudo**.
2. Salvar e verificar chip de tag na lista.
3. Editar e remover a etiqueta → chip desaparece; tag permanece no catálogo.
4. Criar segunda tarefa e reutilizar etiqueta existente.

**API (curl)**:

```bash
# Criar tag
curl -X POST http://localhost:8080/api/v1/tags \
  -H "Content-Type: application/json" \
  -d '{"name":"estudo"}'

# Associar à tarefa
curl -X PUT http://localhost:8080/api/v1/tasks/{TASK_ID}/tags \
  -H "Content-Type: application/json" \
  -d '{"tag_ids":["{TAG_ID}"]}'
```

### 4.3 Subtarefas (US3 — P3)

1. Criar tarefa principal **Projeto X**.
2. Entrar em edição e adicionar subtarefa **Passo 1**.
3. Confirmar que **Passo 1** **não** aparece na lista principal.
4. Marcar subtarefa como concluída → resumo exibe `1/1`.
5. Tarefa principal permanece pendente até conclusão explícita.

**API (curl)**:

```bash
curl -X POST http://localhost:8080/api/v1/tasks/{TASK_ID}/subtasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Passo 1"}'
```

## 5. Testes automatizados

### Backend (JDK 21)

```bash
cd backend
mvn test
```

Testes-chave da evolução:
- `TaskSortingIntegrationTest` — ordenação por vencimento
- `TagsSubtasksContractTest` — contrato tags/subtasks
- `SubtaskApiIntegrationTest` — isolamento da listagem
- `CreateTagUseCaseTest`, `SetTaskTagsUseCaseTest`, `CreateSubtaskUseCaseTest` (após implementação)

### Frontend

```bash
cd frontend
npm test
```

Testes-chave:
- `taskSort.test.ts`, `sortParity.test.ts` — paridade ordenação
- `TaskForm.test.tsx`, `TaskEditForm.test.tsx` — vencimento
- `TagSelector.test.tsx`, `SubtaskList.test.tsx` — componentes evolução

### E2E (requer backend + frontend rodando)

```bash
cd frontend
npx playwright test
```

Cenários:
- `tests/e2e/tasks.spec.ts` — regressão baseline (SC-004)
- `tests/e2e/evolution-organization.spec.ts` — evolução 1

## 6. Regressão baseline (SC-004)

Confirmar que o fluxo original continua funcionando:

1. Criar tarefa **sem** vencimento, tag ou subtarefa.
2. Listar tarefas pendentes (ordenadas por prioridade).
3. Concluir tarefa → desaparece da lista; visível em **Concluídas**.

## 7. Troubleshooting

| Problema | Solução |
|----------|---------|
| `UnsupportedClassVersionError` nos testes | Usar JDK 21 (`JAVA_HOME`) |
| Lista não reordena após editar vencimento | Verificar `taskSort.ts` e invalidação TanStack Query |
| Subtarefa na lista principal | Bug FR-011 — verificar `findPendingTopLevel()` |
| Tags não persistem | Confirmar `PUT /tasks/{id}/tags` após salvar edição |
