# Research: LifeOS — Organização Avançada de Tarefas (Evolução 1)

**Date**: 2026-06-09 | **Plan**: [plan.md](./plan.md) | **Spec**: [spec.md](./spec.md)

## 1. Estratégia de evolução incremental

**Decision**: Estender a implementação existente de `001-lifeos-tasks-goals` sem nova migração Flyway nem reescrita de casos de uso baseline.

**Rationale**:
- O schema `V1__init_schema.sql` já define `due_date`, `tags`, `task_tags` e `subtasks`.
- Controllers (`TagController`, `SubtaskController`) e use cases já existem no repositório.
- A spec 002 exige compatibilidade retroativa (FR-001–FR-003); adicionar campos opcionais e endpoints novos é o caminho de menor risco.
- Reduz tempo de entrega e evita divergência entre features 001 e 002.

**Alternatives considered**:
- *Nova migração V2 com tabelas separadas*: rejeitado — duplicaria estrutura já criada em V1.
- *Reimplementar do zero*: rejeitado — violaria princípio de reaproveitamento e aumentaria risco de regressão.
- *Unificar subtarefa como Task com `parent_task_id`*: rejeitado — o projeto já usa tabela `subtasks` dedicada; mudar agora quebraria contratos e testes existentes.

## 2. Modelo de dados — reutilização

**Decision**: Reutilizar entidades e tabelas de `001-lifeos-tasks-goals/data-model.md` sem alteração de schema.

**Rationale**:
- `tasks.due_date DATE` cobre FR-004/FR-005.
- `tags` + `task_tags` cobrem FR-007/FR-008 com cardinalidade N:M.
- `subtasks` com FK `parent_task_id` cobre FR-010/FR-011 com isolamento via `findPendingTopLevel()`.
- Índice parcial `idx_tasks_pending_list` já otimiza ordenação 4 níveis.

**Alternatives considered**:
- *Tags embutidas como array JSON em `tasks`*: rejeitado — impede reuso de etiquetas e filtros futuros.
- *Subtarefas na mesma tabela `tasks`*: rejeitado — misturaria listagem top-level com filhos; a tabela dedicada simplifica FR-011.

## 3. API REST — endpoints aditivos

**Decision**: Manter contrato OpenAPI de 001 como fonte de verdade; consumir endpoints já definidos para tags e subtarefas.

**Rationale**:
- `PUT /tasks/{id}/tags` com corpo `{ "tag_ids": [...] }` implementa substituição atômica do conjunto (FR-007/FR-008).
- `POST /tags` com deduplicação por nome (`idx_tags_name_lower`) evita catálogo redundante.
- Recursos aninhados `/tasks/{id}/subtasks` seguem REST e Constituição III.
- Baseline `POST/GET /tasks` e `PATCH /tasks/{id}/complete` permanecem compatíveis.

**Alternatives considered**:
- *Tags no POST /tasks*: rejeitado — acoplaria criação; fluxo atual (criar → associar tags) é mais simples e testável.
- *Subtarefas como PATCH em Task*: rejeitado — viola separação de recursos e dificulta conclusão independente (FR-012).

## 4. Ordenação por vencimento

**Decision**: Manter algoritmo de 4 níveis existente (`TaskSortOrder` / `taskSort.ts`); vencimento é critério 2 após prioridade.

**Rationale**:
- Spec 002 preserva prioridade como nível 1 e adiciona vencimento como nível 2 — alinhado ao código atual.
- `NULLS LAST` em `due_date` garante tarefas sem prazo após as com prazo (FR-005).
- Paridade backend/frontend já testada em `TaskSortParityTest` e `sortParity.test.ts`.

**Alternatives considered**:
- *Ordenar só por vencimento (ignorar prioridade)*: rejeitado — quebraria baseline e spec 002 (prioridade precede vencimento).
- *Ordenação apenas no frontend*: rejeitado — violaria FR-006 e SC-002.

## 5. Integração frontend

**Decision**: Estender componentes existentes (`TaskForm`, `TaskEditForm`, `TasksPage`) com `TagSelector` e `SubtaskList`; associar tags após criação via `setTaskTags`.

**Rationale**:
- `TaskForm` já suporta `due_date`; falta apenas `TagSelector` na criação (gap identificado).
- `TasksPage` já orquestra edição com tags/subtasks; melhorar co-localização no item editado reduz fricção (FR-014).
- TanStack Query invalida `["tasks", "pending"]` após mutações — padrão estabelecido.

**Alternatives considered**:
- *Página separada para tags/subtasks*: rejeitado — aumenta atrito (Constituição I).
- *Modal de edição*: rejeitado — edição inline já implementada; evolução mínima preferível.

## 6. Testes e regressão

**Decision**: TDD para gaps; manter testes de contrato/integração existentes; adicionar unit tests de use cases tag/subtask e E2E `evolution-organization.spec.ts`.

**Rationale**:
- SC-004 exige regressão documentada do baseline.
- SC-003 exige 100% dos cenários de visibilidade de subtarefas.
- Testes de contrato `TagsSubtasksContractTest` e `SubtaskApiIntegrationTest` já cobrem API; faltam unit tests puros e E2E de fluxo completo.

**Alternatives considered**:
- *Apenas testes manuais*: rejeitado — viola Constituição II (testabilidade universal).
- *Reescrever suite inteira*: rejeitado — desnecessário; complementar gaps é suficiente.

## 7. Escopo explícito — filtros e metas

**Decision**: Não remover `TaskFilters` e endpoints de filtro herdados de 001; não expandir escopo de filtros nesta evolução.

**Rationale**:
- Spec 002 declara filtros fora de escopo.
- Código existente não interfere no baseline; removê-lo seria regressão desnecessária.
- Metas (`goals`) permanecem inalteradas conforme Assumptions da spec 002.

**Alternatives considered**:
- *Remover filtros para alinhar estritamente à spec 002*: rejeitado — quebraria funcionalidade já entregue em 001 sem benefício para o usuário.

## 8. Preparação para evoluções futuras

**Decision**: Manter portas (`TagRepository`, `SubtaskRepository`), `TaskEnricher` e contrato OpenAPI versionado em `/api/v1/`.

**Rationale**:
- Permite adicionar filtros, notificações de vencimento ou IA sem alterar núcleo de `Task`.
- `TaskEnricher` centraliza enriquecimento de resposta — ponto único para novos campos derivados.
- Versionamento explícito facilita breaking changes futuros em `/api/v2/` se necessário.

**Alternatives considered**:
- *DTOs monolíticos sem enricher*: rejeitado — duplicaria lógica em cada use case.
