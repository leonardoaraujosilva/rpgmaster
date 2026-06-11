package com.rpgmaster.application

import com.rpgmaster.domain.campaign.Turn
import com.rpgmaster.domain.narrative.NarrativeStyle
import com.rpgmaster.infrastructure.OllamaClient
import org.springframework.stereotype.Service

@Service
class GenerateTurnNarrativeUseCase(
    private val ollamaClient: OllamaClient
) {
    fun generate(model: String, turn: Turn, style: NarrativeStyle): Turn {
        val prompt = buildPrompt(turn, style)
        val narrative = ollamaClient.generateNarrative(model, prompt)
        return turn.copy(narrativeText = narrative)
    }

    private fun buildPrompt(turn: Turn, style: NarrativeStyle): String {
        val eventsText = if (turn.events.isNotEmpty()) {
            "Escreva um parágrafo narrando os seguintes eventos de um RPG de mesa:\n" + turn.events.joinToString("\n")
        } else {
            "Não houve ações dos jogadores neste turno. Avance a narrativa autonomamente, gerando os próximos acontecimentos do mundo, a passagem do tempo ou reações de NPCs."
        }

        return """
            $eventsText

            Estilo Narrativo: ${style.tone}
            Perspectiva: ${style.perspective}
            Idioma do texto gerado: ${style.language}
            
            Você deve incorporar o tom e a perspectiva solicitados. Foque apenas na narrativa literária imersiva da aventura, sem saudações ou metalinguagem.
        """.trimIndent()
    }
}
