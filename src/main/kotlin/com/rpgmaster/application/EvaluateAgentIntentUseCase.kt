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
        return ActionIntent(characterId = characterId, description = suggestedAction)
    }

    private fun buildPrompt(profile: CharacterProfile, memory: MemoryBank): String {
        val memoryData = memory.recentMemories.joinToString("\n") {
            "Turno ${it.turnNumber}: Ator ${it.actorId} executou ${it.actionType} no alvo ${it.targetId ?: "Nenhum"} com valor ${it.valueAffected}. Sucesso: ${it.success}. Fato: ${it.rawFact}"
        }

        return """
            [FICHA DO PERSONAGEM (MARKDOWN)]
            ${profile.markdownSheet}

            [HISTORICO E DADOS ESTRUTURADOS DE MEMORIA RECENTE]
            $memoryData

            Baseado integralmente na sua ficha (Identidade, Objetivos, Crenças, Medos, etc.) e na sua memória recente, determine sua próxima ação física e/ou diálogo imediato.
            Gere a resposta em formato JSON contendo as chaves "action" e "speech". Aja exatamente como o personagem agiria.
        """.trimIndent()
    }
}