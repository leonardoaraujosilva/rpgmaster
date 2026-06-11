package com.rpgmaster.domain.character

import java.util.UUID

data class KnownFact(
    val id: UUID = UUID.randomUUID(),
    val fact: String
)

data class KnowledgeRepository(
    val facts: List<KnownFact> = emptyList()
)
