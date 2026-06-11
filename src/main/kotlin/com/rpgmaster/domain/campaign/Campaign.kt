package com.rpgmaster.domain.campaign

import com.rpgmaster.domain.mechanics.ActionIntent
import com.rpgmaster.domain.narrative.NarrativeStyle
import java.util.UUID

data class Campaign(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val ollamaModel: String,
    var narrativeStyle: NarrativeStyle,
    var currentWorldSnapshot: WorldSnapshot,
    val activeCharacterIds: MutableSet<UUID> = mutableSetOf(),
    val pendingIntents: MutableList<ActionIntent> = mutableListOf(),
    var turns: List<Turn> = emptyList()
)
