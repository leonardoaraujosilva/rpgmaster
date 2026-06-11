package com.rpgmaster.application

import com.rpgmaster.domain.campaign.Turn
import com.rpgmaster.domain.campaign.WorldSnapshot
import com.rpgmaster.domain.mechanics.ActionIntent
import com.rpgmaster.domain.mechanics.ActionOutcome
import com.rpgmaster.domain.mechanics.MechanicalEffect
import com.rpgmaster.domain.mechanics.RuleEngine
import com.rpgmaster.domain.character.CharacterRepository
import com.rpgmaster.domain.character.RecentMemory
import org.springframework.stereotype.Service

@Service
class ProcessTurnUseCase(
    private val ruleEngine: RuleEngine,
    private val characterRepository: CharacterRepository
) {
    fun process(turn: Turn, intents: List<ActionIntent>, currentSnapshot: WorldSnapshot): Pair<Turn, WorldSnapshot> {
        val resolutions = mutableListOf<com.rpgmaster.domain.mechanics.ActionResolution>()
        val outcomes = mutableListOf<ActionOutcome>()
        var newSnapshot = currentSnapshot 

        for (intent in intents) {
            val outcome = ruleEngine.evaluate(intent, newSnapshot)
            outcomes.add(outcome)
            resolutions.add(outcome.resolution)
            
            val hpMap = newSnapshot.combatState.hpMap.toMutableMap()
            
            outcome.mechanicalEffects.forEach { effect ->
                when (effect) {
                    is MechanicalEffect.DamageEffect -> {
                        val currentHp = hpMap[effect.targetId] ?: 100
                        hpMap[effect.targetId] = currentHp - effect.amount
                    }
                    is MechanicalEffect.HealEffect -> {
                        val currentHp = hpMap[effect.targetId] ?: 100
                        hpMap[effect.targetId] = currentHp + effect.amount
                    }
                    is MechanicalEffect.StatusEffect -> {
                    }
                }
            }
            
            newSnapshot = newSnapshot.copy(
                combatState = newSnapshot.combatState.copy(hpMap = hpMap)
            )
        }

        val completedTurn = turn.copy(
            intents = intents,
            resolutions = resolutions,
            outcomes = outcomes,
            events = outcomes.flatMap { it.stateChanges }
        )
        
        val turnSummary = completedTurn.events.joinToString(" ")
        completedTurn.participantIds.forEach { characterId ->
            val character = characterRepository.findById(characterId)
            if (character != null) {
                val updatedMemories = character.memoryBank.recentMemories + RecentMemory(event = turnSummary)
                val newMemoryBank = character.memoryBank.copy(recentMemories = updatedMemories)
                characterRepository.save(character.copy(memoryBank = newMemoryBank))
            }
        }

        return Pair(completedTurn, newSnapshot)
    }
}
