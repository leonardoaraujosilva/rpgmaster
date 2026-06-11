package com.rpgmaster.domain.character

import java.util.UUID

data class Identity(val name: String, val background: String)
data class Personality(val traits: List<String>)
data class Goals(val shortTerm: String, val longTerm: String)
data class Beliefs(val coreBeliefs: List<String>)
data class Values(val coreValues: List<String>)
data class Secrets(val hiddenSecrets: List<String>)
data class Fears(val knownFears: List<String>)
data class Relationships(val connections: Map<UUID, String>)

data class CharacterProfile(
    val identity: Identity,
    val personality: Personality,
    val goals: Goals,
    val beliefs: Beliefs,
    val values: Values,
    val secrets: Secrets,
    val fears: Fears,
    val relationships: Relationships
)
