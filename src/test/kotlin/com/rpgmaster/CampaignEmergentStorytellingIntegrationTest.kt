package com.rpgmaster

import com.rpgmaster.application.AddCharacterUseCase
import com.rpgmaster.application.AdvanceTurnUseCase
import com.rpgmaster.application.CreateCampaignUseCase
import com.rpgmaster.application.EvaluateAgentIntentUseCase
import com.rpgmaster.application.CompileFinalChronicleUseCase
import com.rpgmaster.domain.character.CharacterProfile

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.ollama.OllamaContainer
import kotlin.test.assertNotNull
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class CampaignEmergentStorytellingIntegrationTest {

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
    fun `should run an emergent battle with Celtic Archer, Viking Mage, and a Cyclops`() {
        ollama.execInContainer("ollama", "pull", "llama3")

        val worldDesc = "Uma clareira de pedras cinzentas onde a arqueira celta Fiona e o mago viking Olaf enfrentam um Ciclope gigante."
        val masterSheet = "Seja um mestre neutro."
        val narratorSheet = "Fantasia épica e visceral."
        val campaign = createCampaignUseCase.execute("Batalha Épica", "llama3", masterSheet = masterSheet, narratorSheet = narratorSheet, worldDescription = worldDesc)
        assertNotNull(campaign.id)

        val archerProfile = CharacterProfile(
            name = "Fiona",
            markdownSheet = """
                # Identidade
                Fiona, uma arqueira celta das florestas sagradas.
                # Personalidade
                Focada, Ágil, Desconfiada.
                # Objetivos
                - Sobreviver à besta
                - Proteger a floresta
                # Crenças
                - A natureza prove
                - Magia viking é uma abominação
                # Valores
                Coragem e Precisão.
                # Segredos
                Tem medo de fogo.
                # Medos
                Ser esmagada.
            """.trimIndent()
        )
        val archer = addCharacterUseCase.execute(campaign.id, archerProfile)

        val mageProfile = CharacterProfile(
            name = "Olaf",
            markdownSheet = """
                # Identidade
                Olaf, um mago viking que só fala nórdico antigo.
                # Personalidade
                Bruto, Místico, Impaciente.
                # Objetivos
                - Destruir o ciclope
                - Provar o poder de Odin
                # Crenças
                - Valhalla aguarda os bravos
                # Valores
                Glória, Poder.
                # Segredos
                Sua magia falha no escuro.
                # Medos
                Morrer como um covarde.
            """.trimIndent()
        )
        val mage = addCharacterUseCase.execute(campaign.id, mageProfile)

        val cyclopsId = java.util.UUID.randomUUID()
        val newHpMap = campaign.currentWorldSnapshot.combatState.hpMap.toMutableMap()
        newHpMap[cyclopsId] = 40
        val newCombatState = campaign.currentWorldSnapshot.combatState.copy(hpMap = newHpMap)
        campaign.currentWorldSnapshot = campaign.currentWorldSnapshot.copy(combatState = newCombatState)

        assertTrue(ollama.isRunning)

        var turnCount = 0
        while ((campaign.currentWorldSnapshot.combatState.hpMap[cyclopsId] ?: 0) > 0 && turnCount < 5) {
            turnCount++

            val archerIntent = evaluateAgentIntentUseCase.evaluate(archer.id, archer.profile, archer.memoryBank, campaign.ollamaModel)
            val mageIntent = evaluateAgentIntentUseCase.evaluate(mage.id, mage.profile, mage.memoryBank, campaign.ollamaModel)

            val archerAttack = archerIntent.copy(targetId = cyclopsId)
            val mageAttack = mageIntent.copy(targetId = cyclopsId)

            val finalTurn = advanceTurnUseCase.execute(campaign.id, listOf(archerAttack, mageAttack))

            assertNotNull(finalTurn.narrativeText)
            assertTrue(finalTurn.narrativeText!!.isNotBlank())
        }

        val finalHp = campaign.currentWorldSnapshot.combatState.hpMap[cyclopsId] ?: 0
        assertTrue(finalHp <= 0)
        assertTrue(campaign.turns.isNotEmpty())

        val compiledBook = compileFinalChronicleUseCase.compile(campaign.ollamaModel, campaign.turns, narratorSheet, "LIVRO/CONTO")

        println("=== LOG: CRÔNICA FINAL COMPILADA (LIVRO/CONTO) ===")
        println(compiledBook)
        println("==================================================")

        val validationPrompt = """
            Você é um crítico literário especialista em RPG e juiz estrito de comportamento de agentes.
            Analise a seguinte crônica interativa:
            ---
            $compiledBook
            ---
            
            Responda APENAS com um objeto JSON no formato abaixo, sem markdown ou texto adicional:
            {"conteudo": "SIM", "estilo": "SIM"}
            
            Critérios:
            - "conteudo": SIM se a história demonstra obediência extrema às fichas (ex: Fiona demonstrar crença celta ou medo de fogo; Olaf focar em Valhalla/Odin ou demonstrar impaciência). Caso contrário, NAO.
            - "estilo": SIM se o texto obedece às restrições narrativas fornecidas.
        """.trimIndent()

        val validationResponse = ollamaClient.generateIntent(campaign.ollamaModel, validationPrompt)
        val jsonClean = validationResponse.substringAfter("{").substringBefore("}").uppercase()

        assertTrue(jsonClean.contains("CONTEUDO") && jsonClean.contains("SIM"))
        assertTrue(jsonClean.contains("ESTILO") && jsonClean.contains("SIM"))
    }
}