package com.rpgmaster.presentation

data class CreateCampaignRequest(
    val name: String,
    val ollamaModel: String,
    val masterSheet: String,
    val narratorSheet: String,
    val worldDescription: String? = null,
    val initialDay: Int = 1,
    val initialHour: Int = 8,
    val initialWeather: String = "Ensolarado"
)
