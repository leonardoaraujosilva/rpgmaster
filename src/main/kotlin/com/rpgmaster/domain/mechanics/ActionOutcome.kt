package com.rpgmaster.domain.mechanics

import java.util.UUID

sealed class MechanicalEffect {
    data class DamageEffect(val targetId: UUID, val amount: Int) : MechanicalEffect()
    data class HealEffect(val targetId: UUID, val amount: Int) : MechanicalEffect()
    data class StatusEffect(val targetId: UUID, val status: String) : MechanicalEffect()
}

data class ActionOutcome(
    val resolution: ActionResolution,
    val stateChanges: List<String>,
    val mechanicalEffects: List<MechanicalEffect> = emptyList()
)
