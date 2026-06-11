package com.rpgmaster.application

import com.rpgmaster.domain.character.Character
import com.rpgmaster.domain.character.CharacterProfile
import com.rpgmaster.domain.character.CharacterRole
import com.rpgmaster.domain.character.ControlledBy
import com.rpgmaster.domain.character.KnowledgeRepository
import com.rpgmaster.domain.character.MemoryBank
import com.rpgmaster.domain.campaign.CampaignRepository
import com.rpgmaster.domain.character.CharacterRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AddCharacterUseCase(
    private val campaignRepository: CampaignRepository,
    private val characterRepository: CharacterRepository
) {
    fun execute(
        campaignId: UUID,
        profile: CharacterProfile,
        role: CharacterRole = CharacterRole.NPC,
        controlledBy: ControlledBy = ControlledBy.AI
    ): Character {
        val campaign = campaignRepository.findById(campaignId)
            ?: throw IllegalArgumentException("Campaign not found")

        val character = Character(
            profile = profile,
            knowledge = KnowledgeRepository(),
            memoryBank = MemoryBank(),
            role = role,
            controlledBy = controlledBy
        )

        characterRepository.save(character)
        campaign.activeCharacterIds.add(character.id)
        
        val hpMap = campaign.currentWorldSnapshot.combatState.hpMap.toMutableMap()
        hpMap[character.id] = 100
        val newCombatState = campaign.currentWorldSnapshot.combatState.copy(hpMap = hpMap)
        campaign.currentWorldSnapshot = campaign.currentWorldSnapshot.copy(combatState = newCombatState)

        campaignRepository.save(campaign)

        return character
    }
}
