package com.rpgmaster.presentation

import com.rpgmaster.application.AddCharacterUseCase
import com.rpgmaster.domain.character.Character
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class AddCharacterEndpoint(
    private val addCharacterUseCase: AddCharacterUseCase
) {
    @PostMapping("/campaigns/{campaignId}/characters")
    fun addCharacter(
        @PathVariable campaignId: UUID,
        @RequestBody request: AddCharacterRequest
    ): Character {
        return addCharacterUseCase.execute(
            campaignId = campaignId,
            profile = request.profile,
            role = request.role,
            controlledBy = request.controlledBy
        )
    }
}
