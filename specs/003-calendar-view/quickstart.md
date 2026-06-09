# Quickstart: LifeOS — Visualização em Calendário

**Date**: 2026-06-09 | **Plan**: [plan.md](./plan.md)

Guia para validar localmente a visão em calendário após a implementação.

## Pré-requisitos

| Ferramenta | Versão |
|------------|--------|
| Java (JDK) | 21+ |
| Node.js | 20+ |
| Docker Desktop | latest (PostgreSQL) |

## 1. Subir ambiente

```bash
docker compose up -d postgres
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev
```

Frontend: `http://localhost:5173`  
API: `http://localhost:8080/api/v1`

## 2. Acessar calendário

1. Abrir LifeOS no navegador.
2. Clicar em **Calendário** na navegação principal.
3. Confirmar visão mensal com grade de dias (segunda a domingo).

## 3. Validação manual — US1 (visão mensal)

1. Na visão **Tarefas** (lista), criar:
   - "Reunião A" — vencimento **10/06/2026**, prioridade alta
   - "Reunião B" — vencimento **10/06/2026**, prioridade baixa
   - "Sem prazo" — **sem** vencimento
2. Abrir **Calendário** → junho/2026.
3. Verificar:
   - "Reunião A" e "Reunião B" no dia 10 (A antes de B por prioridade).
   - "Sem prazo" **ausente** do calendário.
4. Concluir "Reunião A" na lista → no calendário aparece com estilo diferenciado (atenuado/riscado).

## 4. Validação — US2 (navegação)

1. Avançar/retroceder mês com setas do toolbar.
2. Alternar para visão **Semanal** e **Diária**.
3. Clicar **Hoje** → retorna ao período corrente.
4. Em mobile (&lt; 768px), confirmar visão padrão semanal ou diária legível.

## 5. Validação — US3 (criar/editar)

1. No calendário, clicar em dia vazio (ex.: 20/06/2026).
2. Criar tarefa "Nova do calendário" → `due_date` pré-preenchido.
3. Salvar → tarefa aparece no dia 20.
4. Clicar na tarefa → editar título → salvar → reflete na lista **Tarefas**.

## 6. API (curl)

```bash
# Pendentes no mês
curl "http://localhost:8080/api/v1/tasks?due_after=2026-06-01&due_before=2026-06-30&limit=100"

# Concluídas no mês (após implementação C0)
curl "http://localhost:8080/api/v1/tasks/completed?due_after=2026-06-01&due_before=2026-06-30&limit=100"
```

## 7. Testes automatizados

### Backend

```bash
cd backend
mvn test -Dtest=CalendarTasksIntegrationTest,CompletedTaskFilterTest
```

### Frontend

```bash
cd frontend
npm test
# Testes: calendar.test.ts, calendarSort.test.ts, CalendarPage.test.tsx
```

### E2E

```bash
cd frontend
npx playwright test tests/e2e/calendar.spec.ts
```

## 8. Regressão baseline (SC-007)

```bash
cd frontend
npx playwright test tests/e2e/tasks.spec.ts
```

Confirmar que criar, listar e concluir na visão **Tarefas** permanece inalterado.

## Troubleshooting

| Problema | Solução |
|----------|---------|
| Calendário vazio com tarefas visíveis na lista | Tarefas precisam de `due_date`; verificar filtro do período |
| Concluídas não aparecem | Confirmar implementação de `due_*` em `GET /tasks/completed` |
| Muitas tarefas no dia truncadas | Comportamento esperado ("+N tarefas"); abrir visão diária |
| Lista desatualizada após editar no calendário | Verificar invalidação `["tasks", "pending"]` no hook |
