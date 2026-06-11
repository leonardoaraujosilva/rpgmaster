package com.rpgmaster.application

import com.rpgmaster.domain.campaign.Turn
import com.rpgmaster.domain.mechanics.ActionIntent
import com.rpgmaster.domain.campaign.CampaignRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AdvanceTurnUseCase(
    private val campaignRepository: CampaignRepository,
    private val processTurnUseCase: ProcessTurnUseCase,
    private val generateTurnNarrativeUseCase: GenerateTurnNarrativeUseCase
) {
    fun execute(campaignId: UUID, requestIntents: List<ActionIntent>): Turn {
        val campaign = campaignRepository.findById(campaignId)
            ?: throw IllegalArgumentException("Campaign not found")

        val allIntents = (campaign.pendingIntents + requestIntents).distinctBy { it.id }
        val nextTurnNumber = campaign.turns.size + 1

        val currentTurn = Turn(
            turnNumber = nextTurnNumber,
            participantIds = allIntents.map { it.characterId }.distinct(),
            intents = emptyList(),
            resolutions = emptyList(),
            outcomes = emptyList(),
            events = emptyList()
        )

        val (completedTurn, newSnapshot) = processTurnUseCase.process(currentTurn, allIntents, campaign.currentWorldSnapshot, campaign.ollamaModel, campaign.masterSheet)

        campaign.currentWorldSnapshot = newSnapshot
        campaign.pendingIntents.clear()

        val finalTurn = generateTurnNarrativeUseCase.generate(
            campaign.ollamaModel,
            completedTurn,
            campaign.narratorSheet,
            campaign.turns
        )

        campaign.turns = campaign.turns + finalTurn
        campaignRepository.save(campaign)
        return finalTurn
    }
}