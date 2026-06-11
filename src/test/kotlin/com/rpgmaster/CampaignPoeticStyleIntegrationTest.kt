package com.rpgmaster

import com.rpgmaster.application.AddCharacterUseCase
import com.rpgmaster.application.AdvanceTurnUseCase
import com.rpgmaster.application.CreateCampaignUseCase
import com.rpgmaster.application.EvaluateAgentIntentUseCase
import com.rpgmaster.application.CompileFinalChronicleUseCase
import com.rpgmaster.domain.character.CharacterProfile
import com.rpgmaster.domain.character.RecentMemory
import com.rpgmaster.domain.character.CharacterRole
import com.rpgmaster.domain.character.ControlledBy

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
class CampaignPoeticStyleIntegrationTest {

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
    lateinit var createCampaignUseCase: CreateCampaignUseCase

    @Autowired
    lateinit var addCharacterUseCase: AddCharacterUseCase

    @Autowired
    lateinit var advanceTurnUseCase: AdvanceTurnUseCase

    @Autowired
    lateinit var evaluateAgentIntentUseCase: EvaluateAgentIntentUseCase

    @Autowired
    lateinit var compileFinalChronicleUseCase: CompileFinalChronicleUseCase

    @Autowired
    lateinit var ollamaClient: com.rpgmaster.infrastructure.OllamaClient

    @Test
    fun `should run campaign with strict tragic poetry narrative format`() {
        ollama.execInContainer("ollama", "pull", "qwen2.5:14b")

        val masterSheet = "Mestre melancólico e cruel."
        val narratorSheet = "Poesia trágica e gótica. O texto gerado deve se estruturar rigorosamente em estrofes separadas e versos com quebras de linha explícitas, contendo rimas e métrica melancólica sobre o declínio da alma."

        val worldDescription = "Uma clareira sob um céu morto onde as almas se desfazem em cinzas ao som do vento da noite."
        val campaign = createCampaignUseCase.execute("Crônicas de Cinza", "qwen2.5:14b", masterSheet = masterSheet, narratorSheet = narratorSheet, worldDescription = worldDescription)

        val kaelenProfile = CharacterProfile(
            name = "Kaelen",
            markdownSheet = """
                # Identidade
                Kaelen, Um espectro de um guerreiro que vaga coletando cinzas de seus aliados mortos.
                # Personalidade
                Silencioso, Solene, Resignado.
                # Objetivos
                - Reunir as cinzas no altar
                - Descansar eternamente
                # Crenças
                - Tudo o que é belo está fadado a queimar
                # Valores
                Honra, Silêncio.
                # Segredos
                Ele mesmo já se tornou cinza por dentro.
                # Medos
                O esquecimento total.
            """.trimIndent()
        )
        val kaelen = addCharacterUseCase.execute(campaign.id, kaelenProfile, CharacterRole.HERO, ControlledBy.HUMAN)

        val vesperProfile = CharacterProfile(
            name = "Vesper",
            markdownSheet = """
                # Identidade
                Vesper, Uma bruxa que manipula o tempo através do derretimento de velas negras.
                # Personalidade
                Cruel, Elegante, Poética.
                # Objetivos
                - Apagar a última chama de esperança de Kaelen
                - Congelar o instante da morte
                # Crenças
                - A escuridão estática é a única perfeição possível
                # Valores
                Estagnação, Finitude.
                # Segredos
                Ela chora lágrimas de cera quente.
                # Medos
                O nascer do sol.
            """.trimIndent()
        )
        val vesper = addCharacterUseCase.execute(campaign.id, vesperProfile, CharacterRole.VILLAIN, ControlledBy.AI)

        var kaelenMemory = kaelen.memoryBank
        var vesperMemory = vesper.memoryBank

        var currentTurn = 0
        while (currentTurn < 2) {
            currentTurn++

            val kaelenIntent = evaluateAgentIntentUseCase.evaluate(kaelen.id, kaelen.profile, kaelenMemory, campaign.ollamaModel)
            val vesperIntent = evaluateAgentIntentUseCase.evaluate(vesper.id, vesper.profile, vesperMemory, campaign.ollamaModel)

            val turnResult = advanceTurnUseCase.execute(campaign.id, listOf(kaelenIntent, vesperIntent))

            val summaryEvent = RecentMemory(
                turnNumber = currentTurn,
                actorId = kaelen.id,
                actionType = "NARRATIVE",
                targetId = null,
                valueAffected = 0,
                success = true,
                rawFact = turnResult.narrativeText ?: ""
            )

            kaelenMemory = kaelenMemory.copy(recentMemories = kaelenMemory.recentMemories + summaryEvent)
            vesperMemory = vesperMemory.copy(recentMemories = vesperMemory.recentMemories + summaryEvent)
        }

        val compiledPoetry = compileFinalChronicleUseCase.compile(campaign.ollamaModel, campaign.turns, narratorSheet, "POESIA")

        println("=== LOG: CRÔNICA FINAL COMPILADA (POESIA) ===")
        println(compiledPoetry)
        println("=============================================")

        val judgePrompt = """
            Você é um crítico literário especializado em poesia clássica.
            Avalie se o texto fornecido estruturou-se estritamente na forma de POESIA POÉTICA (com quebras de linhas explícitas divididas em versos, estrofes nítidas e ritmo lírico).
            
            Texto:
            ---
            $compiledPoetry
            ---
            
            Responda EXCLUSIVAMENTE com um objeto JSON no formato abaixo, sem markdown e sem texto explicativo:
            {"valid": "SIM"} ou {"valid": "NAO"}
            
            Critério para SIM: O texto não pode ser uma prosa corrida tradicional ou parágrafo comum. Deve possuir linhas verticalizadas fragmentadas em formato de poema.
        """.trimIndent()

        val validationResponse = ollamaClient.generateIntent(campaign.ollamaModel, judgePrompt)
        val cleanResult = validationResponse.uppercase()
        assertTrue(cleanResult.contains("\"VALID\": \"SIM\"") || cleanResult.contains("\"VALID\":\"SIM\""))
    }
}