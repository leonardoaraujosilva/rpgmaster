package com.rpgmaster.application

import com.rpgmaster.domain.campaign.CampaignRepository
import com.rpgmaster.domain.campaign.Turn
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GeneratePartialNarrativeUseCase(
    private val campaignRepository: CampaignRepository,
    private val generateTurnNarrativeUseCase: GenerateTurnNarrativeUseCase
) {
    fun execute(campaignId: UUID): String {
        val campaign = campaignRepository.findById(campaignId)
            ?: throw IllegalArgumentException("Campaign not found")

        val dummyTurn = Turn(
            turnNumber = campaign.turns.size + 1,
            participantIds = emptyList(),
            intents = campaign.pendingIntents.toList(),
            resolutions = emptyList(),
            outcomes = emptyList(),
            events = emptyList()
        )

        val generatedTurn = generateTurnNarrativeUseCase.generate(
            campaign.ollamaModel,
            dummyTurn,
            campaign.narratorSheet,
            campaign.turns
        )

        return generatedTurn.narrativeText ?: ""
    }
}
