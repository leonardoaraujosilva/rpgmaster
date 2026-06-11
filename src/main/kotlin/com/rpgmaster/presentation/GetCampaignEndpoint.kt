package com.rpgmaster.presentation

import com.rpgmaster.domain.campaign.Campaign
import com.rpgmaster.domain.campaign.CampaignRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class GetCampaignEndpoint(
    private val campaignRepository: CampaignRepository
) {
    @GetMapping("/campaigns/{campaignId}")
    fun getCampaign(@PathVariable campaignId: UUID): Campaign {
        return campaignRepository.findById(campaignId)
            ?: throw RuntimeException("Campanha não encontrada: $campaignId")
    }
}
