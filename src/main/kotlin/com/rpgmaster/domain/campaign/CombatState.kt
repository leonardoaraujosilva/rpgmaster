package com.rpgmaster.domain.campaign

import java.util.UUID

data class CombatState(
    val initiativeOrder: List<UUID>,
    val isCombatActive: Boolean,
    val hpMap: Map<UUID, Int> = emptyMap()
)
