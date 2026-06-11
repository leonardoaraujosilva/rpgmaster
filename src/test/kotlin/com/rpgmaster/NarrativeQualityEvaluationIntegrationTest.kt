package com.rpgmaster

import com.rpgmaster.application.CreateCampaignUseCase
import com.rpgmaster.domain.campaign.Turn
import com.rpgmaster.domain.narrative.NarrativeStyle
import com.rpgmaster.infrastructure.OllamaClient
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.ollama.OllamaContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class NarrativeQualityEvaluationIntegrationTest {

    companion object {
        @Container
        val ollama = OllamaContainer(DockerImageName.parse("ollama/ollama:latest"))

        @JvmStatic
        @DynamicPropertySource
        fun ollamaProperties(registry: DynamicPropertyRegistry) {
            registry.add("ollama.base-url") { ollama.endpoint }
        }
    }

    @Autowired
    lateinit var ollamaClient: OllamaClient

    @Autowired
    lateinit var createCampaignUseCase: CreateCampaignUseCase

    @Test
    fun `should evaluate the narrative quality of a generated campaign`() {
        // Garantir que a imagem do Ollama está baixada no container
        ollama.execInContainer("ollama", "pull", "llama3")

        // Simulando a história gerada
        val campaign = createCampaignUseCase.execute("Campanha Teste Qualidade", "llama3")
        val story = """
            Fiona corre agilmente pelas folhagens antigas, seu arco puxado em um arco perfeito. 
            Olaf levanta seu cajado entalhado em runas e grita para Odin. 
            O ciclope urra e avança, esmagando árvores. 
            Olaf conjura um raio cegante que atinge o olho do monstro. 
            Fiona solta a flecha de prata direto no coração da criatura cega.
            O ciclope cai no chão com um estrondo ensurdecedor. O silêncio retorna à floresta.
        """.trimIndent()

        // Adicionando como um turno figurativo para ter no sistema
        val turn = Turn(
            participantIds = emptyList(),
            intents = emptyList(),
            resolutions = emptyList(),
            outcomes = emptyList(),
            events = emptyList(),
            narrativeText = story
        )
        campaign.turns = listOf(turn)

        val critiquePrompt = """
            Leia a seguinte história e atue como um crítico literário de fantasia e RPG de mesa.
            Avalie: coerência, personalidade, continuidade e estilo narrativo.
            
            História:
            $story
            
            Se a história tiver qualidade adequada, poética e fizer sentido, responda APENAS com a palavra: APROVADO.
            Caso contrário, responda com a palavra: REJEITADO.
        """.trimIndent()

        val response = ollamaClient.generateIntent(campaign.ollamaModel, critiquePrompt)
        
        assertTrue(response.uppercase().contains("APROVADO"), "A qualidade da narrativa foi rejeitada pelo modelo.")
    }
}
