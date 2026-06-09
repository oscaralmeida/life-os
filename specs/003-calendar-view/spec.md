# Feature Specification: LifeOS — Visualização em Calendário

**Feature Branch**: `003-calendar-view`

**Created**: 2026-06-09

**Status**: Draft

**Input**: User description: "Evoluir o sistema LifeOS modernizando a interface de usuário, introduzindo uma visualização em formato de calendário para melhorar a usabilidade na organização de tarefas."

## Contexto e Escopo

Esta especificação descreve uma **evolução incremental** do LifeOS que adiciona uma
**visualização em calendário** à experiência existente, modernizando a interface sem
substituir ou alterar fluxos já entregues.

**Baseline preservado (sem mudança de comportamento)**:

- Criar, listar e concluir tarefas (visão em lista)
- Organização com metas, tags, prazos e subtarefas
- Funcionalidades de sugestão e priorização já disponíveis
- Ordenação e regras de listagem padrão inalteradas

**Novas capacidades nesta entrega**:

- Visualização de tarefas em calendário (diário, semanal e mensal)
- Distribuição de tarefas por data de vencimento
- Navegação entre períodos (dias, semanas e meses)
- Visualização direta de tarefas no calendário
- Criação e edição de tarefas a partir do calendário

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Visualizar tarefas no calendário mensal (Priority: P1)

Como usuário do LifeOS, quero ver minhas tarefas com vencimento distribuídas em um
calendário mensal, para enxergar de relance a carga de trabalho ao longo do mês.

**Why this priority**: A visão mensal é o ponto de entrada natural do calendário e
entrega o maior valor imediato de planejamento temporal; serve de base para as demais
granularidades.

**Independent Test**: Criar tarefas com vencimentos em dias diferentes do mesmo mês,
abrir a visão mensal e verificar que apenas tarefas com data aparecem nos dias corretos,
com estilo diferenciado para concluídas.

**Acceptance Scenarios**:

1. **Given** tarefas pendentes com datas de vencimento no mês exibido, **When** o
   usuário abre a visão de calendário mensal, **Then** cada tarefa aparece no dia
   correspondente à sua data de vencimento.
2. **Given** tarefas sem data de vencimento, **When** o usuário abre qualquer visão de
   calendário, **Then** essas tarefas **não** aparecem no calendário.
3. **Given** tarefas concluídas com data de vencimento, **When** o usuário visualiza o
   calendário, **Then** elas aparecem no dia correspondente com indicação visual
   diferenciada (ex.: estilo atenuado ou riscado).
4. **Given** múltiplas tarefas no mesmo dia, **When** o usuário visualiza esse dia no
   calendário, **Then** as tarefas são ordenadas por prioridade (alta → média → baixa)
   e, em empate, por ordem de criação (mais antiga primeiro).
5. **Given** o usuário está na visão em lista, **When** alterna para o calendário,
   **Then** a listagem padrão permanece acessível e seu comportamento não é alterado.

---

### User Story 2 - Navegar entre períodos e alternar granularidade (Priority: P2)

Como usuário do LifeOS, quero navegar entre dias, semanas e meses e alternar entre
visualizações diária, semanal e mensal, para focar no horizonte temporal que preciso.

**Why this priority**: A navegação temporal transforma o calendário de um quadro estático
em ferramenta de planejamento; depende da visão mensal (P1) estar funcional.

**Independent Test**: Alternar entre visões diária/semanal/mensal, avançar e retroceder
períodos, e confirmar que as tarefas exibidas correspondem ao intervalo visível.

**Acceptance Scenarios**:

1. **Given** o usuário está na visão mensal, **When** avança ou retrocede um mês,
   **Then** o calendário exibe o período correspondente com as tarefas daquele intervalo.
2. **Given** o usuário está na visão semanal, **When** avança ou retrocede uma semana,
   **Then** apenas tarefas com vencimento naquela semana são exibidas.
3. **Given** o usuário está na visão diária, **When** avança ou retrocede um dia,
   **Then** apenas tarefas com vencimento naquele dia são exibidas.
4. **Given** o usuário alterna entre visões diária, semanal e mensal, **When** seleciona
   cada modo, **Then** a interface mantém o contexto temporal (período atual) de forma
   coerente e intuitiva.
5. **Given** o usuário está em qualquer visão de calendário, **When** aciona "Ir para
   hoje", **Then** o calendário centraliza o dia/semana/mês corrente.

---

### User Story 3 - Criar e editar tarefas a partir do calendário (Priority: P3)

Como usuário do LifeOS, quero criar e editar tarefas diretamente no calendário,
para agendar trabalho no contexto do dia em que estou planejando.

**Why this priority**: Completar o ciclo de interação no calendário; depende das visões
(P1) e navegação (P2) estarem disponíveis.

**Independent Test**: Criar tarefa clicando em um dia vazio, editar tarefa existente
pelo calendário, verificar que a data de vencimento é pré-preenchida e que alterações
refletem na lista padrão.

**Acceptance Scenarios**:

1. **Given** o usuário está na visão de calendário, **When** inicia criação de tarefa
   em um dia específico, **Then** o formulário abre com a data de vencimento
   pré-preenchida para aquele dia.
2. **Given** uma tarefa exibida no calendário, **When** o usuário a seleciona para
   editar, **Then** pode alterar título, descrição, prioridade, vencimento e demais
   campos já suportados pelo sistema, e as alterações persistem.
3. **Given** o usuário cria ou edita tarefa pelo calendário, **When** salva com sucesso,
   **Then** a tarefa aparece atualizada no calendário e na visão em lista (quando
   aplicável).
4. **Given** o usuário remove a data de vencimento de uma tarefa pela edição no
   calendário, **When** salva, **Then** a tarefa deixa de aparecer no calendário e
   permanece acessível na visão em lista.
5. **Given** o fluxo existente de criar/editar/concluir tarefas pela lista, **When** o
   usuário utiliza esses fluxos, **Then** o comportamento permanece idêntico ao baseline.

---

### Edge Cases

- **Dia sem tarefas**: célula/dia vazio exibido sem erro; usuário pode criar tarefa
  diretamente no dia.
- **Muitas tarefas no mesmo dia**: interface indica overflow (ex.: "+3 tarefas") sem
  quebrar layout; usuário pode expandir ou abrir visão diária.
- **Tarefa com vencimento fora do período visível**: não aparece até o usuário navegar
  para o período correspondente.
- **Mudança de mês/semana na virada do ano**: navegação funciona corretamente (ex.:
  dezembro → janeiro).
- **Subtarefas**: não aparecem no calendário (apenas tarefas principais de topo);
  consistente com listagem padrão.
- **Fuso horário**: datas de vencimento são tratadas como dia civil local do usuário,
  sem componente de horário nesta fase.
- **Tarefa concluída no calendário**: pode ser marcada como concluída a partir do
  calendário com o mesmo efeito da lista (some da lista padrão de pendentes).
- **Responsividade**: em telas estreitas (mín. 320px), calendário permanece utilizável
  (visão diária ou semanal como padrão em mobile).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema MUST preservar o comportamento atual da visão em lista e de
  todas as funcionalidades existentes (criar, listar, concluir, metas, tags, subtarefas,
  sugestão e priorização).
- **FR-002**: O sistema MUST oferecer visualização em calendário com três modos: diário,
  semanal e mensal.
- **FR-003**: O sistema MUST exibir no calendário **apenas** tarefas principais (top-level)
  que possuam data de vencimento definida.
- **FR-004**: O sistema MUST NOT exibir tarefas sem data de vencimento em qualquer visão
  de calendário.
- **FR-005**: O sistema MUST posicionar cada tarefa no dia correspondente à sua data de
  vencimento.
- **FR-006**: O sistema MUST permitir navegação para o período anterior e posterior
  (dia, semana ou mês conforme o modo ativo).
- **FR-007**: O sistema MUST permitir retornar rapidamente ao período corrente ("hoje").
- **FR-008**: O sistema MUST ordenar tarefas no mesmo dia por prioridade (alta → média →
  baixa) e, em empate, por data de criação (mais antiga primeiro).
- **FR-009**: O sistema MUST diferenciar visualmente tarefas concluídas das pendentes no
  calendário.
- **FR-010**: O sistema MUST permitir criar tarefa a partir de um dia no calendário,
  pré-preenchendo a data de vencimento.
- **FR-011**: O sistema MUST permitir editar tarefa existente a partir do calendário,
  reutilizando os campos e validações já suportados pelo produto.
- **FR-012**: O sistema MUST refletir criações e edições feitas no calendário na visão
  em lista e vice-versa (consistência de dados).
- **FR-013**: O sistema MUST apresentar interface de calendário intuitiva, responsiva e
  em português (Brasil).
- **FR-014**: O sistema MUST integrar a visão de calendário à arquitetura existente sem
  exigir que o usuário abandone fluxos anteriores.

### Ordenação no calendário (mesmo dia)

| Nível | Campo | Direção | Regra |
|-------|-------|---------|-------|
| 1 | Prioridade | Descendente | alta → média → baixa |
| 2 | Data de criação | Ascendente | criada primeiro aparece antes |
| 3 | Identificador interno | Ascendente | desempate final |

**Nota sobre horário**: o modelo atual de vencimento é **data** (sem hora). Nesta fase,
"horário" aplica-se apenas à ordenação intradiária por prioridade e criação, não por
relógio.

### Key Entities

- **Tarefa (no calendário)**: tarefa principal com `due_date` obrigatório para
  aparecer no calendário; exibe título, prioridade, estado (pendente/concluída) e
  opcionalmente tags visuais herdadas do produto.
- **Período de calendário**: intervalo visível (dia, semana ou mês) com referência
  navegável; define quais tarefas são carregadas/exibidas.
- **Modo de visualização**: enumeração diário | semanal | mensal; controla layout e
  granularidade da navegação.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Usuários localizam tarefas de um dia específico no calendário em menos de
  10 segundos na primeira utilização, sem assistência.
- **SC-002**: 100% das tarefas sem data de vencimento permanecem ausentes do calendário
  em testes de aceite documentados.
- **SC-003**: Alternância entre visões diária, semanal e mensal completa em até 1
  segundo percebido pelo usuário.
- **SC-004**: Usuários criam tarefa a partir do calendário com vencimento correto em
  menos de 60 segundos na primeira tentativa.
- **SC-005**: 90% dos participantes de teste de usabilidade navegam entre meses/semanas
  corretamente na primeira tentativa.
- **SC-006**: Interface de calendário é utilizável em viewport de 320px sem perda das
  ações principais (visualizar, navegar, criar).
- **SC-007**: Operações de criar, listar e concluir pela visão em lista passam em testes
  de regressão documentados, demonstrando paridade com o baseline.

## Assumptions

- **Baseline**: todas as funcionalidades descritas no contexto atual estão implementadas
  e operacionais; esta entrega adiciona uma nova visão, não substitui a lista.
- **Vencimento**: campo de data sem componente de hora; expansão futura para horário
  específico está fora desta fase.
- **Subtarefas**: não possuem vencimento próprio e não aparecem no calendário.
- **Tarefas concluídas**: exibidas no calendário com estilo diferenciado; ocultá-las
  por padrão é melhoria opcional futura — nesta fase aparecem diferenciadas.
- **Idioma e locale**: português (Brasil); semana inicia na segunda-feira (padrão pt-BR).
- **Sugestão e priorização**: funcionalidades existentes permanecem acessíveis fora do
  calendário; integração visual no calendário é opcional nesta fase.
- **Dados**: calendário consome as mesmas tarefas já persistidas; não exige novo modelo
  de entidade além de consultas/filtros por intervalo de `due_date`.

## Out of Scope

- Sincronização com calendários externos (Google Calendar, Outlook, etc.).
- Notificações ou lembretes em tempo real.
- Arrastar e soltar tarefas entre dias (drag-and-drop) — pode ser evolução futura.
- Compartilhamento de calendário ou colaboração multiusuário.
- Alteração de regras de listagem padrão, ordenação global ou APIs de domínio além do
  necessário para consultar tarefas por intervalo de vencimento.

## Dependencies

- Funcionalidades baseline do LifeOS e evoluções anteriores (organização com prazos, tags,
  subtarefas).
- Tarefas MUST suportar `due_date` (já entregue em evoluções anteriores).
- Arquitetura frontend/backend existente (SPA + API REST).
