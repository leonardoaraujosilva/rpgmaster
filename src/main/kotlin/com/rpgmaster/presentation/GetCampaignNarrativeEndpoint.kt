package com.rpgmaster.presentation

import com.rpgmaster.domain.campaign.CampaignRepository
import com.rpgmaster.domain.character.CharacterRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class GetCampaignNarrativeEndpoint(
    private val campaignRepository: CampaignRepository,
    private val characterRepository: CharacterRepository
) {
    @GetMapping("/campaigns/{campaignId}/narrative")
    fun getNarrative(@PathVariable campaignId: UUID): List<ChatMessagePayload> {
        val campaign = campaignRepository.findById(campaignId)
            ?: throw IllegalArgumentException("Campaign not found")

        val messages = mutableListOf<ChatMessagePayload>()

        campaign.turns.forEach { turn ->
            // Actions from agents
            turn.intents.forEach { intent ->
                val char = characterRepository.findById(intent.characterId)
                if (char != null) {
                    messages.add(
                        ChatMessagePayload(
                            type = char.role.name, // HERO, VILLAIN, NPC
                            characterId = char.id,
                            characterName = char.profile.name,
                            text = intent.description
                        )
                    )
                }
            }

            // Narrator result
            if (!turn.narrativeText.isNullOrBlank()) {
                messages.add(
                    ChatMessagePayload(
                        type = "NARRATOR",
                        characterId = null,
                        characterName = "Narrador",
                        text = turn.narrativeText
                    )
                )
            }
        }

        return messages
    }
}