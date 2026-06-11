package com.rpgmaster.presentation

import com.rpgmaster.domain.mechanics.ActionIntent
import com.rpgmaster.domain.campaign.CampaignRepository
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class SubmitCharacterIntentEndpoint(
    private val campaignRepository: CampaignRepository
) {
    @PostMapping("/campaigns/{campaignId}/turns/current/intents")
    fun submitIntent(
        @PathVariable campaignId: UUID,
        @RequestBody request: SubmitIntentRequest
    ): String {
        val campaign = campaignRepository.findById(campaignId)
            ?: throw IllegalArgumentException("Campaign not found")
            
        val intent = ActionIntent(
            characterId = request.characterId,
            description = request.description
        )
        
        campaign.pendingIntents.add(intent)
        campaignRepository.save(campaign)
        
        return "Intent '${intent.description}' successfully queued for character ${intent.characterId} in campaign $campaignId."
    }
}
