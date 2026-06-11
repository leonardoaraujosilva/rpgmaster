# RPG Master - Plataforma de Storytelling Emergente

Bem-vindo ao RPG Master, um motor projetado para conciliar a criatividade livre dos modelos de inteligência artificial locais (via Ollama) com a estabilidade de regras de um backend determinístico ("Reality Layer").

## Arquitetura e Premissas

- **Domínio DDD (Kotlin/Spring Boot)**: A fonte da verdade sobre Pontos de Vida (HP), mortes e movimentação fica no Backend. Se um jogador diz "Eu corto a cabeça do dragão", é o `RuleEngine` quem rola os dados internos (simulados) para aceitar ou não.
- **Narrador de IA**: O modelo de linguagem é utilizado apenas para transformar resultados matemáticos em prosas incríveis e sugerir decisões lógicas para NPCs com base na personalidade.
- **Testcontainers**: O backend possui um teste de integração completo (`CampaignEmergentStorytellingIntegrationTest`) que isola o ambiente e interage com o contêiner do Ollama localmente validando o prompt.

## Como Iniciar e Testar Tudo

### Passo 1: Ollama Local
Você deve possuir o [Ollama](https://ollama.com/) instalado na sua máquina rodando na porta padrão (11434).
Para o motor funcionar, puxe o modelo padrão:
```bash
ollama run llama3
```

### Passo 2: Rodando o Backend (Kotlin)
Abra a raiz do projeto de backend (`c:\Users\leo\git\rpgmaster`).
```bash
# Rodar a aplicação principal na porta 8080
./mvnw spring-boot:run

# (Opcional) Rodar a suíte de testes de integração com Testcontainers
./mvnw test
```

### Passo 3: Rodando o Frontend (React)
Abra o repositório do frontend em outro terminal (`c:\Users\leo\git\rpgmaster-front`).
```bash
npm install
npm run dev
```

### Passo 4: Loop de Teste na Interface
1. Abra `http://localhost:5173`.
2. No **Campaign Dashboard**, crie a campanha passando o nome "Aventura Inicial" e digite `llama3` como modelo.
3. No **Character Builder**, adicione um personagem com valores e medos.
4. No **Player View**, digite sua intenção de ataque.
5. No **Narrative Stream**, veja o Ollama sendo acionado via `AdvanceTurnUseCase` e contando a história em tempo real!
