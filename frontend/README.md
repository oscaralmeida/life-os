# LifeOS — Frontend (React + Vite)

SPA em React 18, TypeScript e Vite para o LifeOS.

## Pré-requisitos

| Ferramenta | Versão |
|------------|--------|
| Node.js | 20+ |
| npm | latest |

## Setup local

### 1. Dependências

```powershell
cd frontend
npm install
```

### 2. Variáveis de ambiente

Copie o exemplo e ajuste se necessário:

```powershell
copy .env.example .env.local
```

Conteúdo padrão:

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

### 3. Servidor de desenvolvimento

```powershell
npm run dev
```

Aplicação: http://localhost:5173

Certifique-se de que o backend e o PostgreSQL estejam rodando para integração completa (a partir da Phase 2).

## Estrutura

```text
src/
├── domain/       # Tipos e regras (ex.: ordenação)
├── api/          # Cliente HTTP
├── components/   # UI reutilizável
├── pages/        # Views/rotas
└── hooks/        # TanStack Query hooks

tests/
├── unit/         # Vitest + React Testing Library
└── e2e/          # Playwright (fases posteriores)
```

## Scripts

| Comando | Descrição |
|---------|-----------|
| `npm run dev` | Servidor de desenvolvimento |
| `npm run build` | Build de produção |
| `npm run test` | Testes unitários (Vitest) |
| `npm run preview` | Preview do build |

## Próximas fases

A Phase 2 adicionará tipos de domínio, cliente HTTP, roteamento e paridade de ordenação. Consulte `specs/001-lifeos-tasks-goals/tasks.md`.
