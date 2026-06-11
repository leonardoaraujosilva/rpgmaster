package com.rpgmaster.domain.mechanics

import java.util.UUID

data class ActionResolution(
    val intentId: UUID,
    val intent: ActionIntent,
    val isSuccess: Boolean,
    val mechanicalDescription: String
)
