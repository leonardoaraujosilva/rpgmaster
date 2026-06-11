package com.rpgmaster.presentation

import com.rpgmaster.application.CreateCampaignUseCase
import com.rpgmaster.domain.campaign.Campaign
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class CreateCampaignEndpoint(
    private val createCampaignUseCase: CreateCampaignUseCase
) {
    @PostMapping("/campaigns")
    fun createCampaign(@RequestBody request: CreateCampaignRequest): Campaign {
        return createCampaignUseCase.execute(
            name = request.name,
            ollamaModel = request.ollamaModel,
            masterSheet = request.masterSheet,
            narratorSheet = request.narratorSheet,
            worldDescription = request.worldDescription,
            initialDay = request.initialDay,
            initialHour = request.initialHour,
            initialWeather = request.initialWeather
        )
    }
}
