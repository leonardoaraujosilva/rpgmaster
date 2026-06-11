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
class CampaignCinematicScriptIntegrationTest {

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
    fun `should run campaign with strict cinematic script narrative format`() {
        ollama.execInContainer("ollama", "pull", "qwen2.5:14b")

        val masterSheet = "Mestre rigoroso focando em tensão dramática."
        val narratorSheet = "Roteiro de cinema dramático. Use obrigatoriamente cabeçalhos de cena como INT ou EXT, marcações de câmera, silêncios entre parênteses, falas estilizadas com o nome do personagem em destaque e descrições minuciosas de iluminação expressiva chiaroscuro."

        val worldDescription = "O Teatro de Ópera-Prima está em ruínas. A névoa da Melancolia consome as paredes e as almas daqueles que perderam suas máscaras de porcelana."
        val campaign = createCampaignUseCase.execute("Teatro das Máscaras", "qwen2.5:14b", masterSheet = masterSheet, narratorSheet = narratorSheet, worldDescription = worldDescription)

        val calebProfile = CharacterProfile(
            name = "CALEB",
            markdownSheet = """
                # Identidade
                CALEB, Ex-guardião do teatro real que estraçalhou sua própria máscara para resistir ao vilão.
                # Personalidade
                Torturado, Obstinado, Protetor.
                # Objetivos
                - Impedir que Orpheu corrompa Lyra
                - Destruir os espelhos do teatro
                # Crenças
                - A dor física é melhor que a escravidão espiritual
                # Valores
                Sacrifício, Verdade.
                # Segredos
                Sua sanidade se esvai a cada minuto.
                # Medos
                Esquecer o próprio rosto.
            """.trimIndent()
        )
        val caleb = addCharacterUseCase.execute(campaign.id, calebProfile, CharacterRole.HERO, ControlledBy.HUMAN)

        val orpheuProfile = CharacterProfile(
            name = "ORPHEU",
            markdownSheet = """
                # Identidade
                ORPHEU, O Diretor cruel que controla o destino do teatro através de máscaras de sangue.
                # Personalidade
                Teatral, Calculista, Sadista.
                # Objetivos
                - Forçar Caleb a usar uma nova máscara
                - Corromper a mente de Lyra
                # Crenças
                - O sofrimento humano produz a arte perfeita
                # Valores
                Estética, Controle.
                # Segredos
                Sua imortalidade depende da harmonia da música de Lyra.
                # Medos
                O silêncio absoluto.
            """.trimIndent()
        )
        val orpheu = addCharacterUseCase.execute(campaign.id, orpheuProfile, CharacterRole.VILLAIN, ControlledBy.AI)

        val lyraProfile = CharacterProfile(
            name = "LYRA",
            markdownSheet = """
                # Identidade
                LYRA, Uma violinista cega cuja máscara está trincada, prestes a ser corrompida.
                # Personalidade
                Vulnerável, Resignada, Melancólica.
                # Objetivos
                - Tocar a última melodia
                - Encontrar alívio para a dor em sua mente
                # Crenças
                - A escuridão vai vencer de qualquer forma
                # Valores
                Arte, Paz.
                # Segredos
                Ela ouve a voz da névoa chamando seu nome.
                # Medos
                Tornar-se uma fera sem melodia.
            """.trimIndent()
        )
        val lyra = addCharacterUseCase.execute(campaign.id, lyraProfile, CharacterRole.NPC, ControlledBy.AI)

        var calebMemory = caleb.memoryBank
        var orpheuMemory = orpheu.memoryBank
        var lyraMemory = lyra.memoryBank

        var currentTurn = 0
        while (currentTurn < 3) {
            currentTurn++

            val calebIntent = evaluateAgentIntentUseCase.evaluate(caleb.id, caleb.profile, calebMemory, campaign.ollamaModel)
            val orpheuIntent = evaluateAgentIntentUseCase.evaluate(orpheu.id, orpheu.profile, orpheuMemory, campaign.ollamaModel)
            val lyraIntent = evaluateAgentIntentUseCase.evaluate(lyra.id, lyra.profile, lyraMemory, campaign.ollamaModel)

            val turnResult = advanceTurnUseCase.execute(campaign.id, listOf(calebIntent, orpheuIntent, lyraIntent))

            val summaryEvent = RecentMemory(
                turnNumber = currentTurn,
                actorId = caleb.id,
                actionType = "NARRATIVE",
                targetId = null,
                valueAffected = 0,
                success = true,
                rawFact = turnResult.narrativeText ?: ""
            )

            calebMemory = calebMemory.copy(recentMemories = calebMemory.recentMemories + summaryEvent)
            orpheuMemory = orpheuMemory.copy(recentMemories = orpheuMemory.recentMemories + summaryEvent)
            lyraMemory = lyraMemory.copy(recentMemories = lyraMemory.recentMemories + summaryEvent)
        }

        val compiledScript = compileFinalChronicleUseCase.compile(campaign.ollamaModel, campaign.turns, narratorSheet, "ROTEIRO DE CINEMA")

        println("=== LOG: CRÔNICA FINAL COMPILADA (ROTEIRO DE CINEMA) ===")
        println(compiledScript)
        println("========================================================")

        val judgePrompt = """
            Você é um analista de roteiros cinematográficos profissionais.
            Avalie se o texto a seguir foi escrito utilizando estritamente a estrutura técnica de um ROTEIRO DE CINEMA.
            
            Texto:
            ---
            $compiledScript
            ---
            
            Responda EXCLUSIVAMENTE com um objeto JSON no formato abaixo, sem markdown e sem texto explicativo:
            {"valid": "SIM"} ou {"valid": "NAO"}
            
            Critério para SIM: O texto deve conter cabeçalhos de cena destacados, rubricas descritivas de ações físicas e diálogos formatados individualmente com os nomes dos personagens.
        """.trimIndent()

        val validationResponse = ollamaClient.generateIntent(campaign.ollamaModel, judgePrompt)
        val cleanResult = validationResponse.uppercase()
        assertTrue(cleanResult.contains("\"VALID\": \"SIM\"") || cleanResult.contains("\"VALID\":\"SIM\""))
    }
}