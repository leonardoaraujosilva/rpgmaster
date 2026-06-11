package com.rpgmaster.application

import com.rpgmaster.domain.character.CharacterProfile
import com.rpgmaster.domain.character.MemoryBank
import com.rpgmaster.domain.mechanics.ActionIntent
import com.rpgmaster.infrastructure.OllamaClient
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class EvaluateAgentIntentUseCase(
    private val ollamaClient: OllamaClient
) {
    fun evaluate(characterId: UUID, profile: CharacterProfile, memory: MemoryBank, ollamaModel: String): ActionIntent {
        val prompt = buildPrompt(profile, memory)
        val suggestedAction = ollamaClient.generateIntent(ollamaModel, prompt)
        
        return ActionIntent(
            characterId = characterId,
            description = suggestedAction
        )
    }

    private fun buildPrompt(profile: CharacterProfile, memory: MemoryBank): String {
        return """
            Você é um personagem em um RPG de mesa.
            Seu nome é ${profile.identity.name}. ${profile.identity.background}
            Seus valores: ${profile.values.coreValues.joinToString(", ")}
            Seus medos: ${profile.fears.knownFears.joinToString(", ")}
            Seus objetivos: Curto prazo -> ${profile.goals.shortTerm}, Longo prazo -> ${profile.goals.longTerm}
            Seus segredos: ${profile.secrets.hiddenSecrets.joinToString(", ")}
            
            Memórias Recentes:
            ${memory.recentMemories.joinToString("\n") { it.event }}
            
            Com base em quem você é, descreva em uma única frase qual será sua próxima ação de forma direta.
            Responda APENAS com a ação sugerida. Exemplo: "Eu ataco o inimigo com minha espada."
        """.trimIndent()
    }
}
