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
    private val masterAgentUseCase: MasterAgentUseCase,
    private val characterRepository: CharacterRepository
) {
    fun process(turn: Turn, intents: List<ActionIntent>, currentSnapshot: WorldSnapshot, ollamaModel: String, masterSheet: String): Pair<Turn, WorldSnapshot> {
        val resolutions = mutableListOf<com.rpgmaster.domain.mechanics.ActionResolution>()
        
        val outcomes = masterAgentUseCase.evaluate(intents, currentSnapshot, ollamaModel, masterSheet).toMutableList()
        var newSnapshot = currentSnapshot

        for (outcome in outcomes) {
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
            events = outcomes.flatMap { it.stateChanges },
            stateSnapshotBefore = currentSnapshot,
            stateSnapshotAfter = newSnapshot
        )

        val turnMemories = intents.mapIndexed { index, intent ->
            val outcome = outcomes[index]
            val effect = outcome.mechanicalEffects.firstOrNull()
            val value = when (effect) {
                is MechanicalEffect.DamageEffect -> effect.amount
                is MechanicalEffect.HealEffect -> effect.amount
                else -> 0
            }
            val target = when (effect) {
                is MechanicalEffect.DamageEffect -> effect.targetId
                is MechanicalEffect.HealEffect -> effect.targetId
                else -> intent.targetId
            }

            RecentMemory(
                turnNumber = turn.turnNumber,
                actorId = intent.characterId,
                actionType = intent.description,
                targetId = target,
                valueAffected = value,
                success = true,
                rawFact = outcome.stateChanges.joinToString(" ")
            )
        }

        completedTurn.participantIds.forEach { characterId ->
            val character = characterRepository.findById(characterId)
            if (character != null) {
                val updatedMemories = character.memoryBank.recentMemories + turnMemories
                val newMemoryBank = character.memoryBank.copy(recentMemories = updatedMemories)
                characterRepository.save(character.copy(memoryBank = newMemoryBank))
            }
        }

        return Pair(completedTurn, newSnapshot)
    }
}