# Quickstart: LifeOS — Gerenciamento de Tarefas e Metas

**Date**: 2026-06-02 | **Plan**: [plan.md](./plan.md) | **Stack**: Java/Spring Boot + PostgreSQL

Guia para executar backend e frontend localmente após a implementação (referência para `/speckit-implement`).

## Pré-requisitos

| Ferramenta | Versão mínima |
|------------|---------------|
| Java (JDK) | 21+ |
| Maven ou Gradle | 3.9+ / 8.x |
| Node.js | 20+ |
| npm ou pnpm | latest |
| Docker Desktop | latest (recomendado — PostgreSQL) |
| Git | 2.x |

## Estrutura esperada

```text
life-os/
├── backend/          # API Spring Boot
├── frontend/         # SPA React
├── docker-compose.yml
└── specs/001-lifeos-tasks-goals/
```

## 1. PostgreSQL (obrigatório)

### Opção A — Docker Compose (recomendado)

Na raiz do repositório:

```bash
docker compose up -d postgres
```

Serviço padrão:

| Variável | Valor |
|----------|-------|
| Host | `localhost:5432` |
| Database | `lifeos` |
| User | `lifeos` |
| Password | `lifeos` |

### Opção B — PostgreSQL local

Criar banco e usuário:

```sql
CREATE USER lifeos WITH PASSWORD 'lifeos';
CREATE DATABASE lifeos OWNER lifeos;
```

## 2. Backend (Spring Boot)

### Dependências e build

```bash
cd backend
./mvnw clean install -DskipTests
```

Windows (PowerShell):

```powershell
.\mvnw.cmd clean install -DskipTests
```

### Configuração

Arquivo `backend/src/main/resources/application.yml` (ou variáveis de ambiente):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/lifeos
    username: lifeos
    password: lifeos
  flyway:
    enabled: true
```

Variáveis de ambiente equivalentes:

```powershell
# Windows PowerShell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/lifeos"
$env:SPRING_DATASOURCE_USERNAME = "lifeos"
$env:SPRING_DATASOURCE_PASSWORD = "lifeos"
```

### Migrações Flyway

Executadas automaticamente no startup. Scripts em:

```text
backend/src/main/resources/db/migration/
```

Para validar manualmente:

```bash
./mvnw flyway:migrate
```

### Executar API

```bash
./mvnw spring-boot:run
```

- API base: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

> Porta padrão Spring Boot: **8080**. Ajustar `server.port` se necessário.

### Testes backend

```bash
./mvnw test                              # unit + integration (Testcontainers)
./mvnw test -Dtest="*Contract*"          # validação contra OpenAPI
```

Testcontainers sobe PostgreSQL efêmero automaticamente nos testes de integração.

## 3. Frontend (React)

### Dependências

```bash
cd frontend
npm install
```

### Configuração

Criar `frontend/.env.local`:

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

### Executar dev server

```bash
npm run dev
```

Aplicação: `http://localhost:5173`

### Testes frontend

```bash
npm run test          # unit (Vitest)
npm run test:e2e      # E2E (Playwright — requer backend + PostgreSQL rodando)
```

## 4. Stack completo via Docker Compose

Após implementação de `docker-compose.yml` na raiz:

```bash
docker compose up --build
```

Serviços esperados:

| Serviço | URL |
|---------|-----|
| PostgreSQL | `localhost:5432` |
| Backend | `http://localhost:8080` |
| Frontend | `http://localhost:5173` |

## Fluxo de verificação manual (US1)

1. Garantir PostgreSQL rodando e backend conectado (`/actuator/health` → UP).
2. Abrir `http://localhost:5173`.
3. Criar tarefa com título e prioridade **alta**.
4. Criar segunda tarefa com prioridade **baixa** → deve aparecer abaixo da alta.
5. Marcar tarefa como concluída → desaparece da lista padrão.
6. Acessar visão **Concluídas** → tarefa aparece no histórico.

## Verificação de paridade de ordenação

Fixtures em `backend/src/test/resources/sort-parity/` e `frontend/tests/fixtures/sort-parity/` (mesmos JSON).

```bash
# Backend
./mvnw test -Dtest=TaskSortOrderTest

# Frontend
npm run test -- taskSort
```

Ambos MUST produzir a mesma ordem para cada fixture (FR-003a).

## Troubleshooting

| Problema | Solução |
|----------|---------|
| `Connection refused` ao backend | Verificar PostgreSQL rodando; conferir `SPRING_DATASOURCE_URL` |
| Flyway migration failed | Banco vazio ou versão inconsistente; `flyway:repair` ou recriar DB |
| CORS error no browser | Configurar `CORS_ALLOWED_ORIGINS=http://localhost:5173` no backend |
| 422 ao criar tarefa | Título obrigatório; ver corpo `{ "detail": [...] }` |
| Porta 8080 em uso | `server.port=8081` e atualizar `VITE_API_BASE_URL` |
| Testcontainers falha | Docker Desktop deve estar rodando |

## Próximos passos

1. Executar `/speckit-tasks` para gerar `tasks.md`.
2. Executar `/speckit-implement` para implementar conforme plano.
3. Validar critérios SC-001–SC-006 da [spec.md](./spec.md).
