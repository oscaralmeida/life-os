# Research: LifeOS — Gerenciamento de Tarefas e Metas

**Date**: 2026-06-02 | **Plan**: [plan.md](./plan.md) | **Revisão**: stack Java + PostgreSQL

## 1. Stack Backend

**Decision**: Java 21 LTS + Spring Boot 3.x + Spring Web + Spring Data JPA + Flyway + springdoc-openapi

**Rationale**:
- Spring Boot é o padrão de facto para APIs REST em Java; maduro, escalável e alinhado ao requisito explícito do solicitante.
- springdoc-openapi expõe documentação OpenAPI 3.1 compatível com o contrato em `contracts/openapi.yaml` (Constituição III).
- Clean Architecture viável com domínio puro Java, casos de uso injetados via `@Configuration` e adaptadores Spring na periferia.
- Ecossistema de testes robusto: JUnit 5, Mockito, Spring Boot Test, Testcontainers.

**Alternatives considered**:
- *Python + FastAPI* (plano anterior): OpenAPI nativo, porém substituído por requisito explícito de Java.
- *Quarkus/Micronaut*: menor footprint e startup rápido, porém Spring Boot oferece maior convergência de documentação, hiring e integração JPA/Flyway.
- *Spring WebFlux (reativo)*: desnecessário para CRUD síncrono de tarefas; complexidade adicional sem ganho claro no MVP.

### Dependências Spring Boot (backend)

| Módulo | Uso |
|--------|-----|
| `spring-boot-starter-web` | REST controllers, JSON (Jackson) |
| `spring-boot-starter-data-jpa` | Persistência PostgreSQL |
| `spring-boot-starter-validation` | Bean Validation (`@NotBlank`, etc.) |
| `spring-boot-starter-actuator` | Health check (`/actuator/health`) |
| `postgresql` | Driver JDBC |
| `flyway-core` | Migrações versionadas |
| `springdoc-openapi-starter-webmvc-ui` | Swagger UI + OpenAPI export |

## 2. Stack Frontend

**Decision**: React 18 + TypeScript + Vite + TanStack Query — **inalterado**

**Rationale**:
- React é amplamente conhecido, facilita componentes reutilizáveis (lista, formulários, filtros).
- Vite oferece DX rápida e HMR.
- TanStack Query gerencia cache, refetch e estados de loading/erro para chamadas HTTP.
- TypeScript garante tipos alinhados ao contrato OpenAPI (geração via `openapi-typescript` ou similar).

**Alternatives considered**:
- *Vue 3 + Pinia*: válido, porém menor convergência com ecossistema de geradores OpenAPI→TS no time.
- *Next.js*: SSR desnecessário para SPA interna; adiciona complexidade de deploy.

## 3. Persistência

**Decision**: PostgreSQL 16+ em **todos os ambientes** (desenvolvimento, testes de integração, MVP e produção)

**Rationale**:
- Requisito explícito do solicitante: paridade total entre ambientes, sem SQLite.
- PostgreSQL suporta índices parciais (`WHERE parent_task_id IS NULL`), `NULLS LAST` nativo e concorrência multi-sessão (Constituição VIII).
- Flyway versiona esquema em `backend/src/main/resources/db/migration/`; mesmo dialect em dev e prod elimina surpresas de compatibilidade.
- Testcontainers PostgreSQL garante testes de integração fiéis ao ambiente real.

**Alternatives considered**:
- *SQLite no MVP* (plano anterior): rejeitado — diverge de produção e do requisito atual.
- *H2 in-memory para dev*: rejeitado — dialect diferente de PostgreSQL; risco de queries incompatíveis.

### Setup local PostgreSQL

| Opção | Descrição |
|-------|-----------|
| **Docker Compose** (recomendado) | Serviço `postgres:16` na raiz; backend conecta via `jdbc:postgresql://localhost:5432/lifeos` |
| Instalação nativa | PostgreSQL local na porta 5432; mesmo esquema Flyway |

Variáveis de ambiente padrão:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/lifeos
SPRING_DATASOURCE_USERNAME=lifeos
SPRING_DATASOURCE_PASSWORD=lifeos
```

## 4. Comunicação Frontend ↔ Backend

**Decision**: REST JSON sobre HTTP; prefixo `/api/v1/`; CORS habilitado apenas para origens configuradas — **inalterado**

**Rationale**:
- Atende requisito explícito de integração HTTP e Constituição III (REST).
- Versionamento na URL permite evolução sem breaking changes silenciosos.
- Contrato OpenAPI em `contracts/openapi.yaml` permanece fonte de verdade; springdoc valida conformidade.

**Alternatives considered**:
- *GraphQL*: flexível, porém over-engineering para CRUD de 4 entidades.
- *gRPC*: incompatível com consumo direto do browser sem proxy.

## 5. Ordenação Determinística (FR-003a)

**Decision**: Classe pura `TaskSortOrder` no pacote `domain` (Java) e espelho `frontend/src/domain/taskSort.ts`; testes de paridade com fixtures JSON compartilhadas

**Rationale**:
- Spec exige algoritmo de quatro níveis idêntico em API e UI.
- Classe Java pura (sem Spring) é testável unitariamente com JUnit.
- Backend é fonte de verdade em listagens paginadas; frontend replica para updates otimistas.

**Alternatives considered**:
- *Ordenação só no servidor*: viola FR-003a para renderização local imediata.
- *Ordenação exclusivamente via SQL ORDER BY*: complementar para paginação, mas regra de negócio MUST existir no domínio para paridade e testes.

### Algoritmo (referência canônica)

```text
1. priority DESC   (alta=3, média=2, baixa=1)
2. due_date ASC    (nulls last — tarefas COM vencimento antes das SEM)
3. created_at ASC
4. id ASC          (UUID lexicográfico)
```

Implementação Java sugerida: `Comparator.comparing(...)` encadeado com `nullsLast()` para `due_date`.

## 6. Paginação e Volume (FR-016, SC-003)

**Decision**: Paginação cursor-based em GET `/tasks` e `/tasks/completed`; default `limit=50`, max `100` — **inalterado**

**Rationale**:
- Offset pagination degrada com 10k+ registros.
- Cursor estável com a ordenação determinística (último item da página como cursor composto: priority, due_date, created_at, id).
- PostgreSQL suporta queries eficientes com índice composto parcial.

## 7. Autenticação e Segurança (MVP)

**Decision**: Sem autenticação no MVP; API exposta apenas em localhost ou rede controlada; documentar extensão via Spring Security + JWT

**Rationale**:
- Spec: "Autenticação não especificada; assume-se proteção no plano sem bloquear MVP".
- Constituição VII exige documentar exceção e path de evolução.

**Path futuro**:
- `spring-boot-starter-security` + OAuth2 Resource Server (JWT).
- Coluna `user_id` em todas as entidades; filtros por tenant.
- HTTPS obrigatório em produção; PostgreSQL com TLS e roles de menor privilégio.

## 8. Extensibilidade IA (FR-017, Princípio VI)

**Decision**: Interfaces Java na camada `application` (portas), implementação no-op no MVP — **inalterado**

| Porta | Entrada | Saída | Uso futuro |
|-------|---------|-------|------------|
| `PrioritySuggestionPort` | título, descrição | `Priority` sugerida | Sugestão automática de prioridade |
| `TaskGroupingPort` | lista de tarefas | grupos sugeridos | Agrupamento automático |
| `GoalProgressSummaryPort` | goal_id | texto resumo | Resumo de progresso por meta |

**Rationale**: Domínio permanece livre de SDKs de IA; provedores substituíveis via beans Spring configuráveis.

## 9. Testes

**Decision**:

| Camada | Ferramenta | Escopo |
|--------|------------|--------|
| Backend unit | JUnit 5 + Mockito | Domínio, casos de uso, `TaskSortOrder` |
| Backend integration | Spring Boot Test + Testcontainers PostgreSQL | API + DB real |
| Contract | springdoc + testes REST Assured ou MockMvc vs OpenAPI | Respostas conforme `contracts/openapi.yaml` |
| Frontend unit | Vitest + RTL | Componentes, taskSort |
| E2E | Playwright | Cenários de aceite US1–US4 |

**Rationale**: Constituição II (testabilidade universal); SC-006 exige regras verificáveis; Testcontainers garante paridade PostgreSQL.

## 10. Observabilidade

**Decision**: Logs estruturados via Logback JSON (Spring Boot); `X-Request-Id` por requisição; sem título/descrição de tarefas em logs de produção

**Rationale**: Constituição — observabilidade sem expor dados pessoais (LGPD). Spring Actuator expõe health sem dados sensíveis.

## 11. UI/UX

**Decision**: Layout mobile-first; componentes nativos acessíveis; mensagens de erro em pt-BR; lista como tela principal — **inalterado**

**Rationale**: SC-001, SC-005; Princípio I (simplicidade).

## 12. Formato de Erros API (compatibilidade contrato)

**Decision**: `@ControllerAdvice` customizado mapeia `MethodArgumentNotValidException` e exceções de domínio para HTTP 422 com corpo `{ "detail": [ { "loc", "msg", "type" } ] }` conforme OpenAPI

**Rationale**: Contrato OpenAPI foi definido com formato compatível com validação estruturada; frontend React depende desse formato independentemente da stack backend.

**Alternatives considered**:
- *Problem Details RFC 7807 padrão Spring*: diverge do contrato existente; rejeitado para preservar compatibilidade frontend.
