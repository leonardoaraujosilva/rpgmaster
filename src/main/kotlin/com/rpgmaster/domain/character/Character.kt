package com.rpgmaster.domain.character

import java.util.UUID

enum class CharacterRole { HERO, VILLAIN, NPC, GAME_MASTER }
enum class ControlledBy { HUMAN, AI }

data class Character(
    val id: UUID = UUID.randomUUID(),
    val profile: CharacterProfile,
    val knowledge: KnowledgeRepository,
    val memoryBank: MemoryBank,
    val role: CharacterRole = CharacterRole.NPC,
    val controlledBy: ControlledBy = ControlledBy.AI
)
