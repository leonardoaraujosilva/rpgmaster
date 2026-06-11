package com.rpgmaster.presentation

import java.util.UUID

data class SubmitIntentRequest(
    val characterId: UUID,
    val description: String
)
