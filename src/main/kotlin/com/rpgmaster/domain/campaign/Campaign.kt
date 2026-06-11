package com.rpgmaster.domain.campaign

import com.rpgmaster.domain.mechanics.ActionIntent

import java.util.UUID

data class Campaign(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val ollamaModel: String,
    var masterSheet: String,
    var narratorSheet: String,
    var currentWorldSnapshot: WorldSnapshot,
    val activeCharacterIds: MutableSet<UUID> = mutableSetOf(),
    val pendingIntents: MutableList<ActionIntent> = mutableListOf(),
    var turns: List<Turn> = emptyList()
)