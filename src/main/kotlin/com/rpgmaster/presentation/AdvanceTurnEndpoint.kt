package com.rpgmaster.presentation

import com.rpgmaster.application.AdvanceTurnUseCase
import com.rpgmaster.domain.campaign.Turn
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class AdvanceTurnEndpoint(
    private val advanceTurnUseCase: AdvanceTurnUseCase
) {
    @PostMapping("/campaigns/{campaignId}/turns/advance")
    fun advanceTurn(
        @PathVariable campaignId: UUID,
        @RequestBody request: AdvanceTurnRequest
    ): Turn {
        return advanceTurnUseCase.execute(campaignId, request.intents)
    }
}
