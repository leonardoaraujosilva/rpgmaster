package com.rpgmaster.application

import com.rpgmaster.domain.campaign.Campaign
import com.rpgmaster.domain.campaign.CombatState
import com.rpgmaster.domain.campaign.FactionState
import com.rpgmaster.domain.campaign.LocationState
import com.rpgmaster.domain.campaign.TimeState
import com.rpgmaster.domain.campaign.Turn
import com.rpgmaster.domain.campaign.WorldSnapshot
import com.rpgmaster.domain.campaign.CampaignRepository
import com.rpgmaster.domain.narrative.NarrativeStyle
import com.rpgmaster.infrastructure.OllamaClient
import org.springframework.stereotype.Service

@Service
class CreateCampaignUseCase(
    private val campaignRepository: CampaignRepository,
    private val ollamaClient: OllamaClient
) {
    fun execute(
        name: String,
        ollamaModel: String,
        narrativeStyle: NarrativeStyle? = null,
        worldDescription: String? = null,
        initialDay: Int = 1,
        initialHour: Int = 8,
        initialWeather: String = "Ensolarado"
    ): Campaign {
        val initialSnapshot = WorldSnapshot(
            combatState = CombatState(emptyList(), false),
            locationState = LocationState(emptyMap()),
            factionState = FactionState(emptyMap()),
            timeState = TimeState(initialDay, initialHour, initialWeather)
        )
        
        val style = narrativeStyle ?: NarrativeStyle("Cinematic", listOf("blood", "glory"), "Terceira pessoa", "Português")

        val campaign = Campaign(
            name = name,
            ollamaModel = ollamaModel,
            narrativeStyle = style,
            currentWorldSnapshot = initialSnapshot
        )
        
        val prompt = """
            Aja como o Mestre de Jogo de um RPG de mesa.
            Apresente o mundo e o cenário inicial para os jogadores baseando-se na premissa:
            "${worldDescription ?: "Um mundo genérico de fantasia."}"
            
            Estilo Narrativo: ${style.tone}
            Perspectiva: ${style.perspective}
            Idioma: ${style.language}
            
            Escreva um parágrafo envolvente que introduza a aventura, sem esperar uma ação prévia.
        """.trimIndent()

        val prologueText = ollamaClient.generateNarrative(ollamaModel, prompt)
        
        val prologueTurn = Turn(
            participantIds = emptyList(),
            intents = emptyList(),
            resolutions = emptyList(),
            outcomes = emptyList(),
            events = listOf("Introdução ao mundo"),
            narrativeText = prologueText
        )
        
        campaign.turns = listOf(prologueTurn)

        return campaignRepository.save(campaign)
    }
}
