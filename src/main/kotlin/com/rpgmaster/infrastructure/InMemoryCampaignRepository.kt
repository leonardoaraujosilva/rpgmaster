package com.rpgmaster.infrastructure

import com.rpgmaster.domain.campaign.Campaign
import com.rpgmaster.domain.campaign.CampaignRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class InMemoryCampaignRepository : CampaignRepository {
    private val store = mutableMapOf<UUID, Campaign>()

    override fun save(campaign: Campaign): Campaign {
        store[campaign.id] = campaign
        return campaign
    }

    override fun findById(id: UUID): Campaign? {
        return store[id]
    }
}
