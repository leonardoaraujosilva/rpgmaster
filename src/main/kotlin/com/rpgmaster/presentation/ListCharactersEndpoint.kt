package com.rpgmaster.presentation

import com.rpgmaster.domain.character.Character
import com.rpgmaster.domain.character.CharacterRepository
import com.rpgmaster.domain.campaign.CampaignRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class ListCharactersEndpoint(
    private val campaignRepository: CampaignRepository,
    private val characterRepository: CharacterRepository
) {
    @GetMapping("/campaigns/{campaignId}/characters")
    fun listCharacters(@PathVariable campaignId: UUID): List<Character> {
        val campaign = campaignRepository.findById(campaignId)
            ?: throw RuntimeException("Campanha não encontrada: $campaignId")
        return campaign.activeCharacterIds.mapNotNull { characterRepository.findById(it) }
    }
}
