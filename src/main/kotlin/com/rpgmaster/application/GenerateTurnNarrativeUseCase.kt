package com.rpgmaster.application

import com.rpgmaster.domain.campaign.Turn

import com.rpgmaster.infrastructure.OllamaClient
import org.springframework.stereotype.Service

@Service
class GenerateTurnNarrativeUseCase(
    private val ollamaClient: OllamaClient
) {
    fun generate(model: String, turn: Turn, narratorSheet: String, history: List<Turn>): Turn {
        val prompt = buildPrompt(turn, narratorSheet, history)
        val narrative = ollamaClient.generateNarrative(model, prompt)
        return turn.copy(narrativeText = narrative)
    }

    private fun buildPrompt(turn: Turn, narratorSheet: String, history: List<Turn>): String {
        val factsBuilder = StringBuilder()

        if (turn.intents.isNotEmpty()) {
            factsBuilder.append("Ações tomadas neste turno:\n")
            turn.intents.forEach { intent ->
                factsBuilder.append("- Agente (ID: ${intent.characterId}): ${intent.description}\n")
            }
        }

        if (turn.outcomes.isNotEmpty()) {
            factsBuilder.append("\nConsequências ditadas pelo Mestre:\n")
            turn.outcomes.forEach { outcome ->
                factsBuilder.append("- ${outcome.resolution.mechanicalDescription}\n")
            }
        }

        val turnContextData = factsBuilder.toString()
        // We only take the last 3 turns to avoid context explosion and repetition
        val recentHistory = history.takeLast(3).mapNotNull { it.narrativeText }.joinToString("\n")

        return """
            Você é o Narrador de uma história interativa baseada nestes eventos.
            
            Trechos Recentes da História (Use apenas para contexto de continuidade, NÃO REPITA O QUE JÁ FOI DITO):
            $recentHistory
            
            Novos Eventos Que Acabaram de Acontecer:
            $turnContextData
            
            Diretrizes Obrigatórias de Estilo e Personalidade do Narrador:
            $narratorSheet
            
            Instruções Estritas:
            1. NÃO crie metalinguagem, introduções como "Aqui está a história" ou saudações.
            2. NÃO repita descrições ou frases que já foram usadas no histórico recente. Avance a narrativa.
            3. OBEDEÇA cegamente a sua Ficha de Narrador.
            4. Conte o que aconteceu nos 'Novos Eventos' de forma fluida e alinhada ao tom.
        """.trimIndent()
    }
}