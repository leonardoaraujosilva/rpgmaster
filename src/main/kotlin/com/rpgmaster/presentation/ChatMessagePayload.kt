package com.rpgmaster.presentation

import java.util.UUID

data class ChatMessagePayload(
    val type: String, // "HERO", "VILLAIN", "NARRATOR"
    val characterId: UUID?,
    val characterName: String,
    val text: String
)
