package com.rpgmaster.domain.campaign

import java.util.UUID

data class LocationState(
    val characterLocations: Map<UUID, String>
)
