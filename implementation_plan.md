# Plataforma de Storytelling Emergente (RPG Master)

Desenvolver a base arquitetural e as entidades de domínio para a plataforma de storytelling utilizando Kotlin e Spring Boot (Backend) e React.js (Frontend), conforme os requisitos de arquitetura orientada ao domínio, regras de design restritas (sem Utils, métodos pequenos) e total separação entre o motor de regras (fonte da verdade) e a inteligência artificial (motor de imaginação).

## User Review Required

> [!IMPORTANT]
> - A fonte da verdade do estado (vida, posições, itens) será mantida estritamente nas entidades do backend (**Reality Layer**). O Ollama será usado apenas como "motor de imaginação" (**Narrative Layer**), gerando intenções e textos narrativos.
> - As regras de Clean Code estritas serão seguidas: **não** serão gerados testes, documentação, comentários desnecessários, nem classes genéricas ou de responsabilidades múltiplas ("Utils", "Managers", "Processors").
> - Os controllers não compartilharão `@RequestMapping` no nível da classe.
> - O frontend será construído com **React.js** e consumirá as APIs do backend para visualização da narrativa, controle de personagens humanos e observação do mundo.

## Proposed Changes

A solução é composta por dois repositórios principais: o Backend (`rpgmaster`) e o Frontend (`rpgmaster-front`).

### BACKEND (`com.rpgmaster`) - Kotlin + Spring Boot

#### 1. Domínio (`domain`)
Camada puramente Kotlin, dividida em **Reality Layer** (Estado oficial do jogo) e **Narrative Layer** (Geração de texto).

*Agregado: Campaign (Raiz)*
- **`Campaign`:** O contêiner principal do mundo.
- **`WorldSnapshot`:** Composto por `CombatState`, `LocationState`, `FactionState`, `TimeState`.
- **`Turn`:** O motor de fluxo do tempo. Mantém registro de: Participantes, Intenções (`ActionIntent`), Resoluções (`ActionResolution`), Resultados (`ActionOutcome`), Eventos gerados e a Narrativa gerada.

*Agregado: Character*
- **`Character`:** Entidade para heróis, vilões ou NPCs.
- **`CharacterProfile`:** Agrupa objetos de valor de conflito: `Identity`, `Personality`, `Goals`, `Beliefs`, `Values`, `Secrets`, `Fears`, `Relationships`.
- **`KnowledgeRepository`:** Fatos e verdades absolutas que o personagem conhece.
- **`MemoryBank`:** Estruturado de forma fragmentada para evitar explosão de contexto no LLM: `EpisodicMemory`, `SemanticMemory`, `RelationshipMemory`, `RecentMemory`.

*Agregado: Rules & Mechanics (Reality Layer)*
- **`ActionIntent`:** A intenção declarada. Pode ser sugerida pelo LLM ou pelo Humano.
- **`ActionResolution`:** Como o motor interpreta a intenção (ex: "Acerto Crítico").
- **`ActionOutcome`:** Consequências materiais aplicadas ao mundo (ex: "45 de dano").
- **`RuleEngine`:** Avalia `ActionIntent` -> gera `ActionResolution` -> produz `ActionOutcome` -> altera `WorldSnapshot`.

*Agregado: Narrator (Narrative Layer)*
- **`NarrativeStyle`:** Define os parâmetros tonais e de vocabulário.
- **`NarrativeWriter`:** Interface estratégica para diferentes formas de narrar (ex: `CinematicWriter`, `BardPoetryWriter`, `DarkFantasyWriter`).

#### 2. Casos de Uso (`application`)
- **`EvaluateAgentIntentUseCase`:** Pede ao LLM que sugira uma `ActionIntent` para um NPC.
- **`ProcessTurnUseCase`:** Resolve todas as intenções de um turno via `RuleEngine`, aplica os `ActionOutcomes` e avança o `TimeState`.
- **`GenerateTurnNarrativeUseCase`:** Pega o resultado do `Turn` finalizado e envia ao `NarrativeWriter` para compilar o texto.

#### 3. Controladores (`presentation`)
- **`CreateCampaignEndpoint`**: `@PostMapping("/campaigns")`
- **`SubmitCharacterIntentEndpoint`**: `@PostMapping("/campaigns/{campaignId}/turns/current/intents")`
- **`AdvanceTurnEndpoint`**: `@PostMapping("/campaigns/{campaignId}/turns/advance")`
- **`GetCampaignNarrativeEndpoint`**: `@GetMapping("/campaigns/{campaignId}/narrative")`

#### 4. Infraestrutura (`infrastructure`)
- **`OllamaClient`:** Integração isolada via `FeignClient`.
- **`InMemoryCampaignRepository`:** Para persistência em memória.

#### 5. Refatoração Profunda e Testes (Fase 8)
- **Separação de Arquivos**: Cada DTO terá seu próprio arquivo `.kt`.
- **Configuração de Modelo Dinâmico**: A `Campaign` armazenará o `ollamaModel`.
- **Controllers Funcionais**: Uso intensivo de Use Cases nos controllers.
- **Teste Integrado com Testcontainers**: Cenário do Arqueiro vs Ciclope usando Ollama.

#### 6. Integração Fronteira a Fronteira & Validação Semântica (Fase 9)
- **Validação de Teste via LLM**: O Teste Integrado utilizará o próprio modelo do Ollama como um "avaliador" (LLM-as-a-Judge) enviando a história gerada e perguntando se ela atende estritamente à restrição semântica (se houve uma batalha com arqueira, mago e ciclope).
- **Frontend Real (React)**: Os painéis React terão estados (React `useState`, `useEffect`) mapeando o fluxo completo:
  - Criação da Campanha (via fetch `POST`).
  - Adição de Personagens (via fetch `POST`).
  - Input humano vs IA: A interface solicitará input se o personagem for controlado por um humano, e enviará para o backend. O backend irá resolver tudo.
  - Atualização automática da `NarrativeStream`.
- **Documentação de Uso (`README.md`)**: Criação de um manual passo-a-passo explicando como subir o Ollama, clonar os repositórios, rodar o backend e o frontend, e iniciar a primeira sessão iterativa.

---

### FRONTEND (`rpgmaster-front`) - React.js

Uma aplicação web rica (`create-vite-app` com React), que se conectará à API do Backend.

#### Funcionalidades Principais:
1. **Painel do Mestre (Game Master)**: Configuração de narradores (`NarrativeStyle`), edição do `WorldSnapshot` em tempo real e controle manual de NPCs.
2. **Criação de Personagens**: Formulários complexos para definir perfis ricos (Crenças, Valores, Medos, Segredos).
3. **Visão do Jogador (Player View)**: Interface limpa para submissão de intenções (`ActionIntent`) e visualização da narrativa atual.
4. **Console de Log / Realidade vs Narrativa**: Visualização dividida que mostra o que aconteceu na **Reality Layer** (logs de HP caindo, acertos críticos) e a **Narrative Layer** (o texto literário gerado).

#### Estrutura de Componentes React (Sugestão):
- `CampaignDashboard`: Exibe o estado geral da campanha e lista de personagens.
- `CharacterBuilder`: Componente com steps para configurar a psicologia do personagem.
- `TurnController`: Onde usuários submetem intenções e apertam "Avançar Turno".
- `NarrativeStream`: Componente de chat/log onde a história literária aparece gradualmente.

## Verification Plan
1. O backend em Kotlin roda sem erros, servindo os endpoints REST mapeados rigorosamente.
2. O frontend em React.js inicializa e consome a API do backend de forma reativa.
3. Submeter uma intenção pelo Frontend desencadeia o `RuleEngine` no Backend sem usar LLM para ditar regras de HP.
4. O `NarrativeWriter` consome Ollama via infraestrutura e devolve o texto para a `NarrativeStream` no frontend.
