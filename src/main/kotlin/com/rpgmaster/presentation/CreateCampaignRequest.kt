package com.rpgmaster.presentation

import com.rpgmaster.domain.narrative.NarrativeStyle

data class CreateCampaignRequest(
    val name: String,
    val ollamaModel: String,
    val narrativeStyle: NarrativeStyle? = null,
    val worldDescription: String? = null,
    val initialDay: Int = 1,
    val initialHour: Int = 8,
    val initialWeather: String = "Ensolarado"
)
