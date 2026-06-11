package com.rpgmaster.presentation

import com.rpgmaster.domain.character.CharacterProfile
import com.rpgmaster.domain.character.CharacterRole
import com.rpgmaster.domain.character.ControlledBy

data class AddCharacterRequest(
    val profile: CharacterProfile,
    val role: CharacterRole = CharacterRole.NPC,
    val controlledBy: ControlledBy = ControlledBy.AI
)
