package com.rpgmaster.presentation

import com.rpgmaster.domain.campaign.CampaignRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class GetCampaignNarrativeEndpoint(
    private val campaignRepository: CampaignRepository
) {
    @GetMapping("/campaigns/{campaignId}/narrative")
    fun getNarrative(@PathVariable campaignId: UUID): List<String> {
        val campaign = campaignRepository.findById(campaignId)
            ?: throw IllegalArgumentException("Campaign not found")
            
        return campaign.turns.mapNotNull { it.narrativeText }
    }
}
