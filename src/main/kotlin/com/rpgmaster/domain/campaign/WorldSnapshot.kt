package com.rpgmaster.domain.campaign

data class WorldSnapshot(
    val combatState: CombatState,
    val locationState: LocationState,
    val factionState: FactionState,
    val timeState: TimeState
)
