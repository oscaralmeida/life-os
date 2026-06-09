# Feature Specification: LifeOS — Organização Avançada de Tarefas

**Feature Branch**: `002-task-organization`

**Created**: 2026-06-09

**Status**: Draft

**Input**: User description: "Evoluir o sistema LifeOS adicionando funcionalidades de organização de tarefas, mantendo compatibilidade com o que já foi implementado."

## Contexto e Escopo

Esta especificação descreve uma **evolução incremental** do LifeOS sobre a base já entregue
(criar, listar e concluir tarefas). O objetivo é ampliar a organização sem alterar o
comportamento atual dessas operações centrais.

**Baseline preservado (sem mudança de comportamento)**:

- Criar tarefas com título, descrição e prioridade
- Listar tarefas pendentes na visão padrão (sem concluídas)
- Marcar tarefas como concluídas (e removê-las da lista padrão)

**Novas capacidades nesta entrega**:

- Etiquetas (tags) associadas a tarefas
- Data de vencimento opcional em tarefas
- Subtarefas vinculadas a uma tarefa principal

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Definir prazo de vencimento (Priority: P1)

Como usuário do LifeOS, quero definir e alterar a data de vencimento de uma tarefa,
para priorizar visualmente o que precisa ser feito primeiro.

**Why this priority**: Prazos impactam diretamente a ordenação da lista e a percepção de
urgência; é a base para organização temporal sem depender de tags ou decomposição.

**Independent Test**: Criar tarefas com e sem vencimento, alterar prazos e verificar que
a lista padrão reordena conforme as regras de vencimento, sem quebrar criação, listagem
ou conclusão existentes.

**Acceptance Scenarios**:

1. **Given** o usuário cria ou edita uma tarefa pendente, **When** informa uma data de
   vencimento válida, **Then** a data é persistida e exibida junto à tarefa.
2. **Given** tarefas pendentes com datas de vencimento diferentes no mesmo nível de
   prioridade, **When** o usuário abre a lista padrão, **Then** as tarefas com vencimento
   aparecem ordenadas da data mais próxima para a mais distante.
3. **Given** tarefas pendentes com e sem vencimento no mesmo nível de prioridade,
   **When** o usuário abre a lista padrão, **Then** tarefas com vencimento aparecem
   antes das sem vencimento.
4. **Given** uma tarefa pendente com vencimento definido, **When** o usuário remove o
   vencimento, **Then** a tarefa passa a ser tratada como sem prazo e reposicionada após
   as tarefas com vencimento no mesmo nível de prioridade.
5. **Given** o fluxo existente de criar, listar e concluir tarefas, **When** o usuário
   executa essas ações em tarefas com ou sem vencimento, **Then** o comportamento
   permanece idêntico ao baseline (exceto pela nova informação de prazo e reordenação
   derivada).

---

### User Story 2 - Etiquetar tarefas (Priority: P2)

Como usuário do LifeOS, quero adicionar etiquetas às minhas tarefas, para classificar e
identificar rapidamente o tipo de trabalho.

**Why this priority**: Tags aumentam a organização sem alterar o fluxo principal; dependem
apenas da existência de tarefas (P1 baseline) e complementam prazos.

**Independent Test**: Criar etiquetas, associá-las a tarefas, remover associações e
verificar persistência e exibição, sem impacto na listagem padrão além da informação
visual das tags.

**Acceptance Scenarios**:

1. **Given** o usuário está editando ou criando uma tarefa pendente, **When** adiciona
   uma ou mais etiquetas existentes ou novas, **Then** as etiquetas ficam associadas à
   tarefa e são exibidas na interface.
2. **Given** uma tarefa com etiquetas associadas, **When** o usuário remove uma etiqueta,
   **Then** a associação é desfeita e a etiqueta deixa de aparecer na tarefa (a etiqueta
   em si pode permanecer disponível para outras tarefas).
3. **Given** tarefas com e sem etiquetas na lista padrão, **When** o usuário lista
   tarefas pendentes, **Then** todas as tarefas de topo continuam visíveis conforme
   regras existentes; etiquetas são informação adicional, não filtro obrigatório.
4. **Given** o fluxo existente de criar, listar e concluir tarefas, **When** o usuário
   executa essas ações em tarefas etiquetadas, **Then** o comportamento permanece
   idêntico ao baseline.

---

### User Story 3 - Decompor tarefas em subtarefas (Priority: P3)

Como usuário do LifeOS, quero criar subtarefas dentro de uma tarefa principal, para
quebrar trabalho complexo em passos menores e acompanhar o progresso.

**Why this priority**: Subtarefas exigem modelo de dados e interface adicionais; entregam
valor após prazos e tags estarem disponíveis.

**Independent Test**: Criar subtarefas sob uma tarefa principal, concluí-las
individualmente e confirmar que não aparecem na listagem principal de tarefas.

**Acceptance Scenarios**:

1. **Given** uma tarefa principal pendente, **When** o usuário cria uma subtarefa com
   identificação mínima (título), **Then** a subtarefa é vinculada exclusivamente a essa
   tarefa principal.
2. **Given** uma tarefa principal com subtarefas, **When** o usuário visualiza os
   detalhes da tarefa principal, **Then** vê a lista de subtarefas com seus respectivos
   estados (pendente/concluída).
3. **Given** subtarefas pendentes e concluídas, **When** o usuário abre a lista padrão
   de tarefas, **Then** nenhuma subtarefa aparece como tarefa de topo na listagem
   principal.
4. **Given** uma subtarefa pendente, **When** o usuário a marca como concluída,
   **Then** apenas o estado da subtarefa muda; a tarefa principal permanece pendente
   até ser concluída explicitamente pelo fluxo existente.
5. **Given** o usuário tenta criar subtarefa sem tarefa principal definida, **When**
   confirma a criação, **Then** o sistema impede a operação com mensagem compreensível.
6. **Given** o fluxo existente de criar, listar e concluir tarefas principais, **When**
   o usuário executa essas ações, **Then** o comportamento permanece idêntico ao
   baseline; subtarefas não interferem na contagem nem na presença de tarefas na lista
   padrão.

---

### Edge Cases

- **Vencimento inválido**: datas malformadas ou no passado distante são rejeitadas ou
  tratadas conforme validação padrão do produto, com mensagem clara ao usuário.
- **Tarefa sem vencimento entre tarefas com vencimento**: nunca é intercalada entre
  tarefas datadas no mesmo nível de prioridade; permanece após o grupo com prazo.
- **Empate de vencimento**: quando duas tarefas compartilham prioridade e mesma data de
  vencimento, a ordem secundária existente (data de criação, depois identificador
  interno) é preservada para estabilidade.
- **Etiqueta duplicada na mesma tarefa**: o sistema impede associar a mesma etiqueta mais
  de uma vez à mesma tarefa.
- **Etiqueta sem nome**: criação de etiqueta sem identificação mínima é bloqueada.
- **Subtarefa sem título**: criação é bloqueada com mensagem clara.
- **Subtarefa órfã**: não é possível persistir subtarefa sem referência à tarefa principal.
- **Aninhamento de subtarefas**: subtarefa de subtarefa está fora do escopo; apenas um
  nível de profundidade é suportado.
- **Conclusão da tarefa principal com subtarefas pendentes**: a tarefa principal pode ser
  concluída independentemente do estado das subtarefas (comportamento baseline de
  conclusão preservado); subtarefas pendentes permanecem acessíveis no detalhe da
  tarefa concluída ou conforme regra de histórico já existente.
- **Grande volume**: adicionar tags, prazos e subtarefas não deve impedir listagem e
  conclusão de tarefas principais em bases com milhares de registros.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema MUST preservar o comportamento atual de **criar** tarefas (título
  obrigatório, descrição opcional, prioridade) sem exigir vencimento, etiquetas ou
  subtarefas.
- **FR-002**: O sistema MUST preservar o comportamento atual de **listar** tarefas
  pendentes na visão padrão, ocultando concluídas.
- **FR-003**: O sistema MUST preservar o comportamento atual de **concluir** tarefas
  principais, removendo-as da lista padrão.
- **FR-004**: O sistema MUST permitir definir, alterar e remover data de vencimento
  opcional em tarefas pendentes.
- **FR-005**: O sistema MUST ordenar tarefas pendentes na lista padrão aplicando, após
  a prioridade já existente, data de vencimento ascendente (mais próxima primeiro);
  tarefas **sem** vencimento MUST aparecer **após** todas as **com** vencimento dentro
  do mesmo nível de prioridade.
- **FR-006**: O sistema MUST aplicar o mesmo critério de ordenação por vencimento tanto
  na apresentação ao usuário quanto nas consultas que alimentam a lista padrão,
  produzindo sequência idêntica para a mesma entrada de tarefas.
- **FR-007**: O sistema MUST permitir criar etiquetas reutilizáveis e associá-las a
  tarefas pendentes.
- **FR-008**: O sistema MUST permitir remover associações entre etiquetas e tarefas sem
  excluir obrigatoriamente a etiqueta do catálogo.
- **FR-009**: O sistema MUST exibir etiquetas associadas nas visualizações de tarefa onde
  a informação é relevante para o usuário.
- **FR-010**: O sistema MUST permitir criar subtarefas vinculadas a exatamente uma
  tarefa principal.
- **FR-011**: O sistema MUST NOT exibir subtarefas como tarefas de topo na listagem
  principal de tarefas pendentes.
- **FR-012**: O sistema MUST permitir concluir e reabrir subtarefas independentemente da
  tarefa principal.
- **FR-013**: O sistema MUST persistir vencimentos, etiquetas, associações e subtarefas
  entre sessões.
- **FR-014**: O sistema MUST integrar as novas capacidades à experiência existente de
  forma coerente (criação, edição, detalhe e listagem), sem remover ou renomear ações
  já disponíveis ao usuário.
- **FR-015**: O sistema MUST rejeitar criação de subtarefa sem tarefa principal e de
  registros sem título obrigatório, com feedback compreensível em português (Brasil).

### Ordenação por vencimento (complemento ao baseline)

A ordenação existente por prioridade é **mantida** como primeiro critério. Esta feature
adiciona ou reforça o segundo nível:

| Nível | Campo | Direção | Regra |
|-------|-------|---------|-------|
| 1 | Prioridade | Descendente | alta → média → baixa (baseline existente) |
| 2 | Data de vencimento | Ascendente | mais próxima primeiro; tarefas **sem** vencimento após todas as **com** vencimento |
| 3 | Data de criação | Ascendente | desempate quando prioridade e vencimento coincidem |
| 4 | Identificador interno | Ascendente | desempate final; ordem estável |

**Exemplo** (prioridade média para todas):

| Tarefa | Vencimento | Posição relativa |
|--------|------------|------------------|
| A | 2026-06-10 | 1 (mais próxima) |
| B | 2026-06-15 | 2 |
| C | (sem) | 3 (após todas com prazo) |
| D | (sem) | 4 (desempate por criação/ID) |

### Key Entities

- **Tarefa (principal)**: unidade de trabalho já existente; ganha vencimento opcional,
  zero ou mais etiquetas e zero ou mais subtarefas filhas. Continua sendo o único tipo
  exibido na listagem principal de pendentes.
- **Etiqueta (tag)**: rótulo reutilizável com identificação mínima (nome), associável a
  múltiplas tarefas.
- **Subtarefa**: item dependente de uma única tarefa principal, com título obrigatório e
  estado próprio de conclusão; não participa da listagem principal.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Usuários conseguem adicionar vencimento, etiqueta ou subtarefa a uma tarefa
  existente em menos de 90 segundos na primeira utilização, sem assistência.
- **SC-002**: Em bases de até 1.000 tarefas pendentes, a lista padrão reflete alterações
  de vencimento com atualização visível em até 2 segundos após salvar.
- **SC-003**: 100% dos cenários de aceite de visibilidade confirmam que subtarefas nunca
  aparecem como tarefas de topo na listagem principal.
- **SC-004**: Operações de criar, listar e concluir tarefas principais passam em testes
  de regressão documentados, demonstrando paridade com o baseline antes desta evolução.
- **SC-005**: 90% dos participantes de teste de usabilidade identificam corretamente o
  prazo e as etiquetas de uma tarefa na interface sem treinamento prévio.
- **SC-006**: Com até 10.000 tarefas cadastradas (incluindo subtarefas), operações de
  adicionar vencimento, etiqueta ou subtarefa completam com feedback ao usuário em até
  5 segundos, sem perda de dados.

## Assumptions

- **Baseline**: criar, listar e concluir tarefas principais já está implementado e em
  uso; esta entrega apenas estende o modelo e a interface.
- **Prioridade**: o critério de ordenação por prioridade do baseline permanece válido e
  precede o vencimento; a solicitação de ordenar por prazo aplica-se dentro de cada
  nível de prioridade.
- **Idioma**: interface e mensagens em português (Brasil).
- **Etiquetas**: identificação mínima por nome; cores ou ícones de etiqueta são
  melhorias opcionais fora do escopo mínimo.
- **Subtarefas**: um único nível (sem aninhamento); título obrigatório; sem prioridade
  ou vencimento próprios nesta entrega.
- **Filtros por etiqueta ou prazo**: fora do escopo desta especificação; apenas
  associação, exibição e ordenação por vencimento na lista padrão.
- **Metas**: funcionalidade de metas de longo prazo, se existente em outra entrega, não
  é alterada por esta evolução.
- **Persistência**: dados sobrevivem a reinício do sistema; detalhes de armazenamento
  ficam no planejamento técnico.

## Out of Scope

- Alterar regras ou fluxos de criação, listagem ou conclusão de tarefas principais além
  do necessário para suportar os novos campos e entidades.
- Filtros avançados por etiqueta, prazo ou combinações de critérios.
- Subtarefas aninhadas (mais de um nível de profundidade).
- Metas, integrações externas, IA ou colaboração multiusuário.
- Notificações ou lembretes automáticos de vencimento.

## Dependencies

- Funcionalidades baseline do LifeOS: criar, listar e concluir tarefas principais.
- Arquitetura existente do produto (camadas de domínio, aplicação e interface) deve
  absorver as novas entidades e regras sem reescrita do núcleo.
