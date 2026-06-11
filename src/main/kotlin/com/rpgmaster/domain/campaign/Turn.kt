package com.rpgmaster.domain.campaign

import com.rpgmaster.domain.mechanics.ActionIntent
import com.rpgmaster.domain.mechanics.ActionOutcome
import com.rpgmaster.domain.mechanics.ActionResolution
import java.util.UUID

data class Turn(
    val id: UUID = UUID.randomUUID(),
    val participantIds: List<UUID>,
    val intents: List<ActionIntent>,
    val resolutions: List<ActionResolution>,
    val outcomes: List<ActionOutcome>,
    val events: List<String>,
    val narrativeText: String? = null
)
