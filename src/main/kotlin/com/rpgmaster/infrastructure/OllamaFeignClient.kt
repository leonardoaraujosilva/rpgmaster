package com.rpgmaster.infrastructure

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestBody

data class OllamaGenerateRequest(
    val model: String,
    val prompt: String,
    val stream: Boolean = false
)

data class OllamaGenerateResponse(
    val model: String,
    val response: String,
    val done: Boolean
)

data class OllamaModel(val name: String)
data class OllamaTagsResponse(val models: List<OllamaModel>)

@FeignClient(name = "ollamaClient", url = "\${ollama.base-url}")
interface OllamaFeignClient {
    
    @PostMapping("/api/generate")
    fun generate(@RequestBody request: OllamaGenerateRequest): OllamaGenerateResponse

    @GetMapping("/api/tags")
    fun getTags(): OllamaTagsResponse
}
