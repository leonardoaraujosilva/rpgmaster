# Tarefas Detalhadas e Regras de Negócio - RPG Master

Esta é a lista extensiva de tarefas e definições de negócio para a implementação arquitetural do sistema de storytelling emergente baseada no plano atualizado. Ela foi projetada para que qualquer agente de IA possa dar continuidade ao desenvolvimento de forma autônoma.

---

## 1. Regras de Negócio Fundamentais (Contexto para a IA)

### 1.1 Separação Estrita de Responsabilidades (Reality vs Narrative)
- O **LLM NUNCA deve alterar o WorldSnapshot**. Se o LLM disser "O dragão morreu", isso é **inválido**. O LLM apenas sugere: "O NPC guerreiro ataca a cabeça do dragão com toda sua força".
- O **RuleEngine** recebe a intenção, rola os dados internos (ou avalia as estatísticas) e gera um `ActionOutcome`: "Dano: 50. Dragão HP: 0 (Morto)".
- Esse Outcome é passado de volta para um **NarrativeWriter** (outro prompt LLM) que transforma "Dragão Morto" em prosa: "O guerreiro desce a lâmina com fúria, separando a cabeça da besta em um jato de sangue..."

### 1.2 Estruturação de Memória para Economia de Contexto
- A requisição para o Ollama **não pode** enviar todo o histórico da história.
- Devemos usar a arquitetura de **MemoryBank**:
  - `EpisodicMemory`: Sumarizado pelo LLM de tempos em tempos.
  - `SemanticMemory`: Fatos imutáveis descobertos (ex: fraquezas).
  - `RelationshipMemory`: Apenas os status com personagens presentes na cena atual.
  - `RecentMemory`: Apenas os últimos 5-10 turnos ocorridos.

### 1.3 Composição do Personagem (Conflict Engine)
- Ao pedir uma intenção para o Ollama (NPC), o prompt deve ser montado mesclando os atributos que geram conflito:
  - "Você é {Identity}. Você valoriza {Values}, mas teme {Fears}."
  - "Seu objetivo atual é {Goals} e você esconde o segredo de que {Secrets}."

---

## 2. Tarefas - Backend (Kotlin + Spring Boot)

### Fase 1: Domain Modeling - Reality Layer
- `[x]` Criar o agregado `Campaign` (Raiz). Deve possuir um UUID e conter a referência para o mundo atual e personagens inscritos.
- `[x]` Criar o conceito de `Turn` (Mantém registro de: Participantes do Turno, Array de `ActionIntent`, Array de `ActionResolution`, Array de `ActionOutcome`, Eventos gerados e `NarrativeText`).
- `[x]` Criar os estados fragmentados do mundo:
  - `WorldSnapshot` (agrega os abaixo)
  - `CombatState` (ordem de iniciativa, matriz de posições simples ou zonas)
  - `LocationState` (Onde os personagens estão fisicamente)
  - `TimeState` (Dia, Hora, Clima)
- `[x]` Criar a estrutura de `Character` e o `CharacterProfile`.
- `[x]` Implementar componentes do perfil de conflito: `Identity`, `Personality`, `Goals`, `Beliefs`, `Values`, `Secrets`, `Fears`, `Relationships` (Data classes imutáveis).
- `[x]` Implementar o sistema de conhecimento (`KnowledgeRepository`, contendo instâncias de `KnownFact`).
- `[x]` Implementar o sistema de memória em compartimentos (`MemoryBank`, contendo `EpisodicMemory`, `SemanticMemory`, `RelationshipMemory`, `RecentMemory`).
- `[x]` Modelar o fluxo imutável de ações (`ActionIntent`, `ActionResolution`, `ActionOutcome`).
- `[x]` Criar o motor `RuleEngine` (Deve ter um método `evaluate(intent: ActionIntent, state: WorldSnapshot): ActionOutcome`).

### Fase 2: Domain Modeling - Narrative Layer
- `[x]` Criar `NarrativeStyle` (Data class com tom, restrição de vocabulário, etc.).
- `[x]` Criar a interface `NarrativeWriter` (`write(outcomes: List<ActionOutcome>, style: NarrativeStyle): String`).
- `[x]` Implementar estratégias (`CinematicWriter`, `BardPoetryWriter`).

### Fase 3: Application / Use Cases (Apenas Regras de Fluxo)
- `[x]` Implementar `EvaluateAgentIntentUseCase` (Para NPCs. Monta o prompt com o `CharacterProfile` e `MemoryBank` restrito, envia para o LLM e recebe uma `ActionIntent`).
- `[x]` Implementar `ProcessTurnUseCase` (Itera pelas `ActionIntents` recebidas dos humanos e NPCs, passa pelo `RuleEngine`, aplica ao `WorldSnapshot`, guarda os `ActionOutcomes` no `Turn`).
- `[x]` Implementar `GenerateTurnNarrativeUseCase` (Uso do `NarrativeWriter` para descrever o Turn finalizado).

### Fase 4: Infrastructure
- `[x]` Configurar `OllamaClient` utilizando `RestClient` nativo do Spring.
- `[x]` Implementar formatação de Prompts no cliente Ollama isolando essa sujeira do domínio.
- `[x]` Implementar repositórios In-Memory (`InMemoryCampaignRepository`).

### Fase 5: Presentation / API (Controllers Limpos)
- `[x]` `CreateCampaignEndpoint` (@PostMapping("/campaigns")).
- `[x]` `AddCharacterEndpoint` (@PostMapping("/campaigns/{campaignId}/characters")).
- `[x]` `SubmitCharacterIntentEndpoint` (@PostMapping("/campaigns/{campaignId}/turns/current/intents")).
- `[x]` `AdvanceTurnEndpoint` (@PostMapping("/campaigns/{campaignId}/turns/advance") - Este executa a resolução e gera a narrativa).
- `[x]` `GetCampaignNarrativeEndpoint` (@GetMapping("/campaigns/{campaignId}/narrative")).

### Fase 8: Refatoração Profunda e Testcontainers
- `[x]` Separar classes DTOs (ex: `SubmitIntentRequest`) em arquivos `.kt` independentes no pacote de presentation ou application.
- `[x]` Atualizar o agregado `Campaign` para incluir a propriedade `ollamaModel: String`.
- `[x]` Criar e implementar `CreateCampaignUseCase` recebendo o modelo do Ollama.
- `[x]` Criar e implementar `AddCharacterUseCase` e acoplar ao `AddCharacterEndpoint`.
- `[x]` Implementar inteiramente a lógica do `ProcessTurnUseCase` para interpretar danos de HP e estados (Reality Layer).
- `[x]` Acoplar todos os UseCases reais nos Controllers.
- `[x]` Adicionar dependências do Testcontainers (`testcontainers-bom`, `ollama`, `junit-jupiter`) no `pom.xml`.
- `[x]` Escrever o `CampaignEmergentStorytellingIntegrationTest` subindo o OllamaContainer com o modelo e executando o cenário: Mestre + Arqueira Celta + Mago Viking vs Ciclope.

### Fase 9: Integração React Completa, Validação Semântica e Documentação
- `[x]` **Testes**: Atualizar o `CampaignEmergentStorytellingIntegrationTest` para pegar a história completa, enviar como um Prompt de Validação para o próprio Ollama, e testar se a resposta afirma que a restrição de narrativa (Arqueira, Mago e Ciclope) foi atendida.
- `[x]` **Backend (Ajuste Frontend)**: Garantir CORS habilitado e suporte adequado para o frontend em `http://localhost:5173`.
- `[x]` **Frontend (Lógica)**: Codificar serviços utilitários em `/src/api` para isolar chamadas de fetch à porta 8080.
- `[x]` **Frontend (UI Automática)**: Implementar estados locais nos componentes para permitir que:
  - O Mestre crie a campanha e digite o modelo local.
  - Personagens sejam adicionados via formulários dinâmicos.
  - Jogadores insiram textos no `PlayerView` (Human) enquanto a IA narra as reações dos NPCs na mesma janela de chat (`NarrativeStream`).
- `[x]` **Documentação**: Redigir o `README.md` exaustivo com as premissas, configuração do Ollama, comandos Maven e npm para execução.


---

## 3. Tarefas - Frontend (React.js)

### Fase 6: Inicialização do Projeto e Configuração Base
- `[x]` Inicializar o projeto na pasta `rpgmaster-front` com `create-vite-app` (Template React, preferencialmente TypeScript).
- `[x]` Criar sistema básico de design e roteamento.
- `[x]` Configurar chamadas à API local (`fetch` ou `axios` apontando para o backend Spring).

### Fase 7: Painéis e Componentes
- `[x]` Desenvolver `CampaignDashboard` (Listagem das campanhas ativas).
- `[x]` Desenvolver `CharacterBuilder` (Formulários modulares e detalhados para criar um personagem com Identidade, Valores, Segredos, etc.).
- `[x]` Desenvolver `PlayerView` e `TurnController` (Input textual para o usuário escrever: "Eu ataco o dragão").
- `[x]` Desenvolver `NarrativeStream` (Estilo chat/terminal iterativo onde os textos literários gerados vão aparecendo).
- `[x]` Desenvolver `WorldStateInspector` (Um painel "developer/mestre" ocultável para visualizar a **Reality Layer** mudando em tempo real: HP caindo, memórias sendo adicionadas, fatos sendo gravados).

---

## Observações de Controle
Qualquer agente pegando estas tarefas deve marcar com `[x]` as tarefas concluídas. Ao finalizar um épico (Fase), deve fazer um commit/checkpoint para garantir a integridade da arquitetura sem misturar responsabilidades. Não crie pacotes Utils e não junte controllers. Cada arquivo deve ser autoexplicativo.
