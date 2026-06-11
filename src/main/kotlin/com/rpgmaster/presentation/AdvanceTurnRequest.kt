package com.rpgmaster.presentation

import com.rpgmaster.domain.mechanics.ActionIntent

data class AdvanceTurnRequest(
    val intents: List<ActionIntent>
)
