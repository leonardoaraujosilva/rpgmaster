package com.rpgmaster.presentation

import com.rpgmaster.infrastructure.OllamaClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ListModelsEndpoint(
    private val ollamaClient: OllamaClient
) {
    @GetMapping("/models")
    fun listModels(): List<String> {
        return ollamaClient.getAvailableModels()
    }
}
