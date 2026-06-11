package com.rpgmaster.domain.mechanics

import com.rpgmaster.domain.campaign.WorldSnapshot
import org.springframework.stereotype.Component

@Component
class DiceBasedRuleEngine : RuleEngine {
    override fun evaluate(intent: ActionIntent, state: WorldSnapshot): ActionOutcome {
        val roll = (1..20).random()
        val isSuccess = roll >= 10
        
        val resolutionStr = if (isSuccess) "Sucesso (Rolou $roll)" else "Falha (Rolou $roll)"
        val resolution = ActionResolution(
            intentId = intent.id,
            intent = intent,
            isSuccess = isSuccess,
            mechanicalDescription = resolutionStr
        )
        
        val changes = mutableListOf<String>()
        val effects = mutableListOf<MechanicalEffect>()
        
        if (isSuccess) {
            changes.add("Ação concluída com sucesso: ${intent.description.take(30)}...")
            if (intent.targetId != null) {
                val damage = roll + 5
                effects.add(MechanicalEffect.DamageEffect(intent.targetId, damage))
                changes.add("Causou $damage de dano ao alvo.")
            }
        } else {
            changes.add("Ação falhou.")
        }
        
        return ActionOutcome(
            resolution = resolution,
            stateChanges = changes,
            mechanicalEffects = effects
        )
    }
}
