package com.rpgmaster.domain.mechanics

import com.rpgmaster.domain.campaign.WorldSnapshot

interface RuleEngine {
    fun evaluate(intent: ActionIntent, state: WorldSnapshot): ActionOutcome
}
