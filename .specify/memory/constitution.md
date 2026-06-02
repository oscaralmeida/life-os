<!--
Sync Impact Report
- Version change: (template/unversioned) → 1.0.0
- Modified principles: N/A (initial adoption)
- Added sections: Core Principles (8), Padrões Técnicos, Fluxo de Desenvolvimento, Governance
- Removed sections: Template placeholders
- Templates: ✅ plan-template.md (Constitution Check gates)
           ✅ tasks-template.md (testabilidade obrigatória)
           ⚠ spec-template.md (já alinhado — sem alteração necessária)
           ⚠ constitution-template.md (mantido como template genérico)
- Deferred TODOs: none
-->

# LifeOS Constitution

## Core Principles

### I. Simplicidade e Usabilidade

O sistema MUST priorizar interfaces e fluxos claros, com o mínimo de atrito para o
usuário. Toda funcionalidade MUST ser compreensível sem documentação extensa.
Complexidade técnica MUST permanecer oculta atrás de abstrações estáveis.

**Rationale**: LifeOS existe para organizar a vida do usuário; fricção e curva de
aprendizado elevada contradizem o propósito do produto.

### II. Testabilidade Universal (NON-NEGOTIABLE)

Toda funcionalidade entregue MUST ser verificável por testes automatizados
(unitários, de integração e/ou de contrato, conforme o escopo). Cada feature MUST
definir cenários de aceite testáveis antes ou em paralelo à implementação. Código
sem caminho de teste MUST ser rejeitado em revisão.

**Rationale**: Garante regressão controlada, documentação executável e confiança
para evoluir o sistema com segurança.

### III. APIs REST

Todas as APIs públicas MUST seguir o estilo REST: recursos nomeados, verbos HTTP
semânticos, códigos de status padronizados, representações consistentes (JSON) e
versionamento explícito quando necessário. Desvios MUST ser documentados e
justificados na revisão de design.

**Rationale**: Contratos previsíveis facilitam clientes, integrações e manutenção
por múltiplos times.

### IV. Extensibilidade e Evolução

O design MUST permitir novas funcionalidades sem reescrita ampla do núcleo.
Módulos MUST ter responsabilidades coesas, contratos estáveis e baixo acoplamento.
Breaking changes MUST seguir política de versionamento e migração documentada.

**Rationale**: LifeOS crescerá em domínios e integrações; a arquitetura deve
absorver mudanças incrementalmente.

### V. Clean Architecture

O código MUST organizar-se em camadas com dependências apontando para o domínio:
entidades e regras de negócio no centro; casos de uso na aplicação; adaptadores
(HTTP, persistência, mensageria) na periferia. Frameworks e detalhes de
infraestrutura MUST NOT vazar para o domínio.

**Rationale**: Separação clara preserva testabilidade, substituibilidade de
infraestrutura e clareza das regras de negócio.

### VI. Prontidão para Integração com IA

Pontos de extensão para capacidades de IA MUST ser definidos sem acoplar o domínio
a provedores específicos. Contratos de entrada/saída, limites de dados enviados a
modelos e fallbacks MUST ser explicitados. Integrações de IA MUST ser opcionais e
substituíveis.

**Rationale**: IA é evolutiva; o núcleo do LifeOS deve permanecer estável enquanto
provedores e modelos mudam.

### VII. Segurança e Privacidade dos Dados

Dados de usuários MUST ser protegidos em trânsito e em repouso. Autenticação,
autorização e princípio do menor privilégio MUST ser aplicados em todo acesso.
Dados sensíveis MUST NOT ser expostos em logs, erros ou telemetria. Conformidade
com requisitos legais aplicáveis (ex.: LGPD) MUST ser considerada em cada feature.

**Rationale**: LifeOS trata informações pessoais; falhas de segurança são
inaceitáveis para a confiança do usuário.

### VIII. Performance e Concorrência

O sistema MUST suportar múltiplos usuários simultâneos sem degradação inaceitável.
Metas de latência, throughput e uso de recursos MUST ser definidas por feature e
validadas sob carga representativa. Gargalos identificados MUST ter plano de
mitigação antes do release.

**Rationale**: Crescimento de base de usuários exige capacidade desde o design, não
como correção reativa.

## Padrões Técnicos

- **Stack e dependências**: Escolhas MUST favorecer componentes maduros, auditáveis
  e com suporte a testes automatizados.
- **Persistência**: Esquemas e migrações versionados; acesso via interfaces na
  camada de infraestrutura, nunca direto do domínio.
- **Observabilidade**: Logs estruturados, métricas e rastreamento MUST permitir
  diagnóstico em produção sem expor dados pessoais.
- **Contratos**: Especificações OpenAPI ou equivalente MUST acompanhar endpoints
  REST novos ou alterados.

## Fluxo de Desenvolvimento

- Toda feature MUST passar pelo **Constitution Check** no plano de implementação
  antes da pesquisa (Phase 0) e revalidação após o design (Phase 1).
- Pull requests MUST demonstrar cobertura de testes para o comportamento alterado.
- Violações de princípios MUST ser registradas na tabela **Complexity Tracking**
  do plano, com justificativa e alternativa mais simples rejeitada.
- Revisões MUST verificar alinhamento com REST, Clean Architecture, segurança e
  testabilidade antes do merge.

## Governance

Esta constituição supersede práticas ad hoc do projeto. Emendas MUST ser propostas
via `/speckit.constitution`, documentadas com bump de versão semântico e data de
ratificação atualizada.

- **MAJOR**: Remoção ou redefinição incompatível de princípios.
- **MINOR**: Novo princípio ou expansão material de orientação.
- **PATCH**: Clarificações, correções de redação, sem mudança semântica.

Compliance MUST ser verificado em `/speckit-plan`, `/speckit-tasks`,
`/speckit-implement` e `/speckit-analyze`. Conflitos com a constituição são
CRITICAL até resolução (ajuste de spec/plano/tarefas ou emenda explícita da
constituição).

**Version**: 1.0.0 | **Ratified**: 2026-06-02 | **Last Amended**: 2026-06-02
