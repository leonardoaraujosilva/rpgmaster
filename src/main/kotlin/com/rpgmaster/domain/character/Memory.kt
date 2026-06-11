package com.rpgmaster.domain.character

import java.util.UUID

data class EpisodicMemory(val id: UUID = UUID.randomUUID(), val summary: String)
data class SemanticMemory(val id: UUID = UUID.randomUUID(), val fact: String)
data class RelationshipMemory(val targetId: UUID, val memory: String)

data class RecentMemory(
    val id: UUID = UUID.randomUUID(),
    val turnNumber: Int,
    val actorId: UUID,
    val actionType: String,
    val targetId: UUID?,
    val valueAffected: Int,
    val success: Boolean,
    val rawFact: String
)

data class MemoryBank(
    val episodicMemories: List<EpisodicMemory> = emptyList(),
    val semanticMemories: List<SemanticMemory> = emptyList(),
    val relationshipMemories: List<RelationshipMemory> = emptyList(),
    val recentMemories: List<RecentMemory> = emptyList()
)