# Feature Specification: LifeOS — Gerenciamento de Tarefas e Metas

**Feature Branch**: `001-lifeos-tasks-goals`

**Created**: 2026-06-02

**Status**: Draft

**Input**: User description: "Construir um sistema chamado LifeOS para gerenciamento de tarefas e metas, unificando tarefas diárias e metas de longo prazo para profissionais e estudantes."

## Clarifications

### Session 2026-06-02

- Q: Qual critério secundário de ordenação quando tarefas têm a mesma prioridade? → A: Data de vencimento (ascendente — mais próxima primeiro); tarefas sem vencimento aparecem após todas as com vencimento dentro do mesmo nível de prioridade.
- Q: Como ordenar tarefas com mesma prioridade e mesma data de vencimento? → A: Data de criação (ascendente — criada primeiro aparece antes); se ainda empatar, identificador interno (ascendente).
- Q: Como ordenar tarefas sem data de vencimento entre si? → A: Por data de criação (ascendente), depois identificador interno (ascendente); posicionadas após tarefas com vencimento na mesma prioridade.
- Q: Como garantir consistência entre backend e frontend? → A: Mesmo algoritmo determinístico de quatro níveis (prioridade → vencimento → criação → ID), documentado na spec e aplicado identicamente em consultas/API e na interface.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Gerenciar tarefas do dia a dia (Priority: P1)

Como profissional ou estudante, quero criar tarefas com título, descrição e prioridade,
visualizá-las em uma lista ordenada e marcá-las como concluídas, para organizar meu
trabalho diário sem perder o que ainda está pendente.

**Why this priority**: É o núcleo do LifeOS; sem criar, listar e concluir tarefas o
produto não entrega valor.

**Independent Test**: Pode ser validado criando tarefas com diferentes prioridades,
verificando a ordem da lista padrão (sem concluídas) e marcando uma tarefa como concluída
até ela desaparecer da visão padrão.

**Acceptance Scenarios**:

1. **Given** o usuário está na lista padrão de tarefas, **When** cria uma tarefa com
   título, descrição e prioridade (baixa, média ou alta), **Then** a tarefa aparece na
   lista pendente com os dados informados.
2. **Given** existem tarefas pendentes com prioridades diferentes, **When** o usuário
   abre a lista padrão, **Then** as tarefas são exibidas na ordem determinística
   (prioridade → vencimento → criação → identificador interno), conforme regras de
   ordenação da lista padrão.
3. **Given** uma tarefa pendente na lista, **When** o usuário a marca como concluída,
   **Then** ela deixa de aparecer na lista padrão e permanece registrada como concluída.
4. **Given** o usuário tenta salvar uma tarefa sem título, **When** confirma a criação,
   **Then** o sistema impede o salvamento e informa que o título é obrigatório.

---

### User Story 2 - Prazos e edição de tarefas (Priority: P2)

Como usuário, quero definir data de vencimento e editar tarefas existentes, para
ajustar compromissos quando planos mudam.

**Why this priority**: Prazos impactam ordenação e urgência; edição é necessária para
manter a lista confiável ao longo do tempo.

**Independent Test**: Criar tarefas com e sem vencimento, alterar prazo e conteúdo,
verificar reordenação na lista padrão.

**Acceptance Scenarios**:

1. **Given** uma tarefa pendente, **When** o usuário adiciona ou altera a data de
   vencimento, **Then** a tarefa passa a ser ordenada por prazo dentro da mesma
   prioridade na lista padrão.
2. **Given** uma tarefa pendente, **When** o usuário edita título, descrição ou
   prioridade, **Then** as alterações são persistidas e refletidas na lista.
3. **Given** tarefas com vencimento em datas diferentes, **When** o usuário visualiza a
   lista padrão, **Then** tarefas com data aparecem antes das sem data, dentro do mesmo
   nível de prioridade, ordenadas da data mais próxima para a mais distante.
4. **Given** duas tarefas de mesma prioridade e mesma data de vencimento, **When** o
   usuário visualiza a lista padrão, **Then** a tarefa criada primeiro aparece antes;
   se a data de criação também for igual, a de menor identificador interno aparece
   antes.
5. **Given** tarefas sem data de vencimento na mesma prioridade, **When** o usuário
   visualiza a lista padrão, **Then** elas aparecem após as com vencimento e são
   ordenadas entre si por data de criação (mais antiga primeiro) e, em empate, por
   identificador interno.

---

### User Story 3 - Metas e vínculo com tarefas (Priority: P3)

Como usuário, quero criar metas de longo prazo e associar tarefas a uma meta, para
enxergar como o trabalho diário contribui para objetivos maiores.

**Why this priority**: Diferencia o LifeOS de um simples to-do; conecta operacional
com estratégico.

**Independent Test**: Criar meta, vincular várias tarefas a ela, confirmar que cada
tarefa pertence a no máximo uma meta e que a meta agrega suas tarefas.

**Acceptance Scenarios**:

1. **Given** o usuário está na área de metas, **When** cria uma meta com identificação
   mínima (nome/título), **Then** a meta fica disponível para associação.
2. **Given** uma meta e tarefas pendentes, **When** o usuário vincula uma tarefa à
   meta, **Then** a tarefa passa a pertencer exclusivamente a essa meta.
3. **Given** uma tarefa já vinculada a uma meta, **When** o usuário associa a outra
   meta, **Then** o vínculo anterior é substituído (a tarefa permanece em apenas uma
   meta).
4. **Given** uma meta com várias tarefas vinculadas, **When** o usuário consulta a
   meta, **Then** visualiza todas as tarefas associadas a ela.

---

### User Story 4 - Etiquetas, filtros e subtarefas (Priority: P4)

Como usuário, quero etiquetar tarefas, filtrar por prioridade, prazo e tags, e
decompor tarefas em subtarefas, para encontrar rapidamente o que importa e quebrar
trabalho complexo.

**Why this priority**: Aumenta organização em volume maior de tarefas; depende do
fluxo básico (P1–P2) já estável.

**Independent Test**: Adicionar tags, criar subtarefas sob uma tarefa principal,
aplicar filtros e validar resultados sem alterar regras de lista padrão.

**Acceptance Scenarios**:

1. **Given** uma tarefa pendente, **When** o usuário adiciona uma ou mais etiquetas,
   **Then** as tags ficam associadas à tarefa e podem ser usadas em filtros.
2. **Given** tarefas com prioridades, prazos e tags variados, **When** o usuário aplica
   filtros por prioridade, prazo e/ou tags, **Then** apenas tarefas pendentes que
   atendem aos critérios são exibidas (lista padrão continua ocultando concluídas).
3. **Given** uma tarefa principal pendente, **When** o usuário cria subtarefas,
   **Then** cada subtarefa pertence à tarefa principal e pode ser concluída
   independentemente.
4. **Given** subtarefas pendentes e concluídas, **When** o usuário visualiza a tarefa
   principal, **Then** vê o status das subtarefas sem que subtarefas concluídas
   apareçam como tarefas de topo na lista padrão.

---

### Edge Cases

- **Tarefa sem título**: criação e edição são bloqueadas com mensagem clara; nenhum
  registro inválido é persistido.
- **Tarefas duplicadas**: títulos iguais são permitidos; cada tarefa é identificada de
  forma única pelo sistema (o usuário distingue por descrição, prazo, meta ou tags).
- **Grande volume (>10.000 tarefas)**: listagens e filtros permanecem utilizáveis com
  paginação ou carregamento progressivo; operações de criação e conclusão não falham
  por volume.
- **Tarefa concluída**: não aparece na lista padrão; usuário pode consultá-la em visão
  separada de concluídas (assumida para auditoria e histórico).
- **Subtarefa órfã**: não é possível criar subtarefa sem tarefa principal definida.
- **Meta sem tarefas**: meta permanece válida; lista de tarefas da meta pode estar vazia.
- **Filtros sem resultado**: interface informa que nenhuma tarefa pendente corresponde
  aos critérios, sem erro técnico exposto ao usuário.
- **Empate total na ordenação**: quando prioridade, vencimento e data de criação são
  iguais, o identificador interno (menor primeiro) garante ordem estável e repetível.
- **Tarefas sem vencimento**: nunca são intercaladas entre tarefas com vencimento na
  mesma prioridade; ficam sempre no final desse grupo.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema MUST permitir criar tarefas com título obrigatório, descrição
  opcional e prioridade (baixa, média, alta).
- **FR-002**: O sistema MUST rejeitar criação ou edição de tarefa sem título, com
  feedback compreensível ao usuário.
- **FR-003**: O sistema MUST listar tarefas pendentes na visão padrão aplicando o
  algoritmo de ordenação determinístico definido em **Ordenação da lista padrão**
  (abaixo).
- **FR-003a**: Backend (consultas/API) e frontend (exibição) MUST aplicar o mesmo
  algoritmo de ordenação, produzindo a mesma sequência para a mesma entrada de tarefas.
- **FR-004**: O sistema MUST ocultar tarefas concluídas da lista padrão de pendentes.
- **FR-005**: O sistema MUST permitir marcar e desmarcar tarefas como concluídas,
  persistindo o estado.
- **FR-006**: O sistema MUST permitir editar título, descrição, prioridade e data de
  vencimento de tarefas pendentes.
- **FR-007**: O sistema MUST permitir criar metas e associar tarefas a metas.
- **FR-008**: O sistema MUST garantir que cada tarefa pertença a no máximo uma meta
  por vez.
- **FR-009**: O sistema MUST permitir que uma meta agregue várias tarefas.
- **FR-010**: O sistema MUST permitir adicionar e remover etiquetas em tarefas.
- **FR-011**: O sistema MUST permitir filtrar tarefas pendentes por prioridade, prazo
  (intervalo ou vencimento) e etiquetas, isoladamente ou em combinação.
- **FR-012**: O sistema MUST permitir criar subtarefas vinculadas a uma tarefa
  principal; subtarefas MUST NOT aparecer como tarefas de topo na lista padrão.
- **FR-013**: O sistema MUST persistir todos os dados de tarefas, metas, tags,
  vínculos e estados de conclusão entre sessões.
- **FR-014**: O sistema MUST oferecer interface web simples e responsiva para criar,
  editar, concluir, filtrar e associar tarefas e metas.
- **FR-015**: O sistema MUST suportar consulta de tarefas concluídas fora da lista
  padrão (visão de histórico/arquivo).
- **FR-016**: O sistema MUST permanecer utilizável com pelo menos 10.000 tarefas
  cadastradas (listagem, filtro e conclusão sem perda de dados).
- **FR-017**: O sistema MUST ser projetado para evolução futura com capacidades de IA,
  sem exigir IA nesta entrega (pontos de extensão conceituais: sugestão de prioridade,
  agrupamento automático, resumo de progresso por meta).

### Ordenação da lista padrão

A lista padrão de tarefas pendentes MUST ser ordenada por comparação em cascata,
sempre na mesma ordem, tanto no backend quanto no frontend:

| Nível | Campo | Direção | Regra |
|-------|-------|---------|-------|
| 1 | Prioridade | Descendente | alta → média → baixa |
| 2 | Data de vencimento | Ascendente | mais próxima primeiro; tarefas **sem** vencimento após todas as **com** vencimento (dentro da mesma prioridade) |
| 3 | Data de criação | Ascendente | criada primeiro aparece antes (desempate quando prioridade e vencimento coincidem, ou entre tarefas sem vencimento) |
| 4 | Identificador interno | Ascendente | desempate final; garante ordem estável e repetível |

**Consistência**: a mesma coleção de tarefas MUST produzir sempre a mesma sequência,
independentemente de onde a ordenação é aplicada (servidor ou cliente).

**Exemplos** (prioridade abreviada: A=alta, M=média, B=baixa; venc.=vencimento;
criação= data/hora de criação; id=identificador interno):

| Tarefa | Prioridade | Vencimento | Criação | ID | Posição |
|--------|------------|------------|---------|-----|---------|
| T1 | A | 2026-06-10 | 2026-06-01 | uuid-002 | 1 |
| T2 | A | 2026-06-10 | 2026-06-02 | uuid-001 | 2 |
| T3 | A | (sem) | 2026-06-01 | uuid-003 | 3 |
| T4 | A | (sem) | 2026-06-01 | uuid-004 | 4 |
| T5 | M | 2026-06-05 | 2026-06-03 | uuid-005 | 5 |

Ordem resultante: **T1 → T2 → T3 → T4 → T5**

- T1 antes de T2: mesma prioridade e vencimento; T1 criada antes.
- T2 antes de T3: T3 não tem vencimento; tarefas com vencimento vêm primeiro.
- T3 antes de T4: mesma prioridade, ambas sem vencimento, mesma criação; uuid-003 < uuid-004.
- T4 antes de T5: prioridade alta (T3/T4) precede média (T5).

Segundo exemplo — apenas tarefas sem vencimento, prioridade alta:

| Tarefa | Prioridade | Vencimento | Criação | ID | Posição |
|--------|------------|------------|---------|-----|---------|
| X | A | (sem) | 2026-06-01 | uuid-010 | 1 |
| Y | A | (sem) | 2026-06-03 | uuid-008 | 2 |
| Z | A | (sem) | 2026-06-03 | uuid-012 | 3 |

Ordem resultante: **X → Y → Z** (por criação; Y antes de Z por ID menor).

### Key Entities

- **Tarefa**: unidade de trabalho com título (obrigatório), descrição, prioridade,
  data de vencimento opcional, data de criação (definida pelo sistema na criação),
  identificador interno único, estado (pendente/concluída), vínculo opcional a uma
  meta, etiquetas e subtarefas filhas.
- **Meta**: objetivo de longo prazo que agrupa zero ou mais tarefas; cada tarefa
  referencia no máximo uma meta.
- **Etiqueta (tag)**: rótulo reutilizável aplicado a tarefas para classificação e
  filtro.
- **Subtarefa**: tarefa dependente de uma tarefa principal; herda contexto da principal
  e possui próprio estado de conclusão.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Usuários conseguem criar uma tarefa completa (título + prioridade) em
  menos de 60 segundos na primeira utilização.
- **SC-002**: A lista padrão de tarefas pendentes é apresentada ao usuário em tempo
  percebido como imediato (atualização visível em até 2 segundos) para bases de até
  1.000 tarefas pendentes.
- **SC-003**: Com 10.000 tarefas cadastradas, operações de criar, filtrar e concluir
  tarefa completam sem erro de dados e com feedback ao usuário em até 5 segundos.
- **SC-004**: 90% dos participantes de teste de usabilidade marcam uma tarefa como
  concluída corretamente na primeira tentativa, sem assistência.
- **SC-005**: Interface é utilizável em viewport de celular (largura mínima 320px) e
  desktop sem perda das ações principais (criar, listar, concluir, filtrar).
- **SC-006**: 100% das regras de negócio declaradas (título obrigatório, uma meta por
  tarefa, lista padrão sem concluídas, ordenação determinística de quatro níveis com
  paridade backend/frontend) são verificáveis por cenários de aceite automatizados ou
  manuais documentados.

## Assumptions

- **Público**: profissionais e estudantes em uso individual; multi-usuário e contas
  serão detalhados no planejamento técnico alinhado à constituição (segurança e
  privacidade).
- **Idioma**: interface e mensagens em português (Brasil).
- **Duplicatas**: tarefas com título idêntico são permitidas; unicidade é garantida por
  identificador interno, não pelo título.
- **Metas**: criação e edição de nome/descrição de meta estão no escopo; exclusão de
  meta desvincula tarefas sem apagá-las.
- **Subtarefas**: não suportam aninhamento além de um nível (subtarefa de subtarefa
  fora do escopo inicial).
- **IA e integrações externas**: explicitamente fora desta feature; apenas
  extensibilidade conceitual conforme FR-017.
- **Persistência**: dados sobrevivem a reinício do sistema; backup e replicação são
  decisões de implementação no plano.
- **Autenticação**: não especificada pelo solicitante; assume-se proteção de dados no
  plano conforme constituição do projeto, sem bloquear o MVP de gestão de tarefas para
  um único usuário ou ambiente controlado.

## Out of Scope

- Funcionalidades de inteligência artificial (sugestões automáticas, chat, etc.).
- Integrações com calendários externos, e-mail, mensageria ou ferramentas de terceiros.
- Aplicativos nativos móveis (apenas interface web responsiva nesta entrega).
- Colaboração em tempo real ou compartilhamento de metas entre usuários distintos.
