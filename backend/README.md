# LifeOS — Backend (Spring Boot)

API REST em Java 21 + Spring Boot 3.x para gerenciamento de tarefas e metas.

## Pré-requisitos

| Ferramenta | Versão |
|------------|--------|
| JDK | 21+ |
| Maven | 3.9+ |
| Docker Desktop | PostgreSQL via `docker compose` |

## Setup local

### 1. PostgreSQL

Na raiz do repositório:

```powershell
docker compose up -d postgres
```

Credenciais padrão: banco `lifeos`, usuário `lifeos`, senha `lifeos`, porta `5432`.

### 2. Build e execução

```powershell
cd backend
mvn clean install -DskipTests
mvn spring-boot:run
```

Endpoints úteis após subir:

| Recurso | URL |
|---------|-----|
| Health | http://localhost:8080/actuator/health |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Swagger UI | http://localhost:8080/swagger-ui.html |

### 3. Variáveis de ambiente (opcional)

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/lifeos"
$env:SPRING_DATASOURCE_USERNAME = "lifeos"
$env:SPRING_DATASOURCE_PASSWORD = "lifeos"
```

## Estrutura (Clean Architecture)

```text
src/main/java/com/lifeos/
├── domain/           # Entidades e regras puras
├── application/      # Casos de uso e portas
└── infrastructure/   # REST, JPA, configuração
```

## Testes

```powershell
mvn test
```

Testes de integração usam Testcontainers (requer Docker em execução).

## Próximas fases

A Phase 2 adicionará migrações Flyway, entidades de domínio, casos de uso e endpoints REST. Consulte `specs/001-lifeos-tasks-goals/tasks.md`.
