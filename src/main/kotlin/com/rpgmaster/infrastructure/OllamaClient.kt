package com.rpgmaster.infrastructure

import org.springframework.stereotype.Component

@Component
class OllamaClient(
    private val feignClient: OllamaFeignClient
) {
    fun generateIntent(model: String, prompt: String): String {
        val request = OllamaGenerateRequest(
            model = model,
            prompt = prompt,
            stream = false
        )
        val response = feignClient.generate(request)
        return response.response.trim()
    }

    fun generateNarrative(model: String, prompt: String): String {
        val request = OllamaGenerateRequest(
            model = model,
            prompt = prompt,
            stream = false
        )
        val response = feignClient.generate(request)
        return response.response.trim()
    }

    fun getAvailableModels(): List<String> {
        return feignClient.getTags().models.map { it.name }
    }
}
