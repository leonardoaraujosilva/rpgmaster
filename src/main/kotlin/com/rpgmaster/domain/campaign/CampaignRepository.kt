package com.rpgmaster.domain.campaign

import java.util.UUID

interface CampaignRepository {
    fun save(campaign: Campaign): Campaign
    fun findById(id: UUID): Campaign?
}
