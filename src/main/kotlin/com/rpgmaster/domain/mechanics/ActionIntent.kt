package com.rpgmaster.domain.mechanics

import java.util.UUID

data class ActionIntent(
    val id: UUID = UUID.randomUUID(),
    val characterId: UUID,
    val description: String,
    val targetId: UUID? = null
)
