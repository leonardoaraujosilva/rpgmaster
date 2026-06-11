package com.rpgmaster.presentation

import com.rpgmaster.application.GeneratePartialNarrativeUseCase
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/campaigns")
class GeneratePartialNarrativeEndpoint(
    private val useCase: GeneratePartialNarrativeUseCase
) {
    @PostMapping("/{campaignId}/narrative/partial")
    fun generatePartialNarrative(@PathVariable campaignId: UUID): Map<String, String> {
        val narrative = useCase.execute(campaignId)
        return mapOf("narrative" to narrative)
    }
}
