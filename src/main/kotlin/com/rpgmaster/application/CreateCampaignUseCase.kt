package com.rpgmaster.application

import com.rpgmaster.domain.campaign.Campaign
import com.rpgmaster.domain.campaign.CombatState
import com.rpgmaster.domain.campaign.FactionState
import com.rpgmaster.domain.campaign.LocationState
import com.rpgmaster.domain.campaign.TimeState
import com.rpgmaster.domain.campaign.Turn
import com.rpgmaster.domain.campaign.WorldSnapshot
import com.rpgmaster.domain.campaign.CampaignRepository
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
        masterSheet: String,
        narratorSheet: String,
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

        val campaign = Campaign(
            name = name,
            ollamaModel = ollamaModel,
            masterSheet = masterSheet,
            narratorSheet = narratorSheet,
            currentWorldSnapshot = initialSnapshot
        )

        val prompt = """
            Aja como o Mestre de Jogo de um RPG de mesa.
            Ficha do Mestre:
            $masterSheet
            
            Apresente o mundo e o cenário inicial para os jogadores baseando-se na premissa:
            "${worldDescription ?: "Um mundo genérico de fantasia."}"
            
            Ficha do Narrador (estilo a ser adotado):
            $narratorSheet
            
            Escreva um parágrafo envolvente que introduza a aventura, sem esperar uma ação prévia.
        """.trimIndent()

        val prologueText = ollamaClient.generateNarrative(ollamaModel, prompt)

        val prologueTurn = Turn(
            turnNumber = 0,
            participantIds = emptyList(),
            intents = emptyList(),
            resolutions = emptyList(),
            outcomes = emptyList(),
            events = listOf("Introdução ao mundo"),
            narrativeText = prologueText,
            stateSnapshotBefore = initialSnapshot,
            stateSnapshotAfter = initialSnapshot
        )

        campaign.turns = listOf(prologueTurn)

        return campaignRepository.save(campaign)
    }
}