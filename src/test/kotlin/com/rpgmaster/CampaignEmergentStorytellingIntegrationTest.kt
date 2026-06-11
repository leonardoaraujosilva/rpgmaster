package com.rpgmaster

import com.rpgmaster.application.AddCharacterUseCase
import com.rpgmaster.application.AdvanceTurnUseCase
import com.rpgmaster.application.CreateCampaignUseCase
import com.rpgmaster.application.EvaluateAgentIntentUseCase
import com.rpgmaster.domain.character.Beliefs
import com.rpgmaster.domain.character.CharacterProfile
import com.rpgmaster.domain.character.Fears
import com.rpgmaster.domain.character.Goals
import com.rpgmaster.domain.character.Identity
import com.rpgmaster.domain.character.Personality
import com.rpgmaster.domain.character.Relationships
import com.rpgmaster.domain.character.Secrets
import com.rpgmaster.domain.character.Values
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.ollama.OllamaContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class CampaignEmergentStorytellingIntegrationTest {

    companion object {
        // We use llama3 or whatever small model is realistically downloadable in a pipeline. 
        // For local, we assume 'llama3' is pulled or we pull it. 
        // Note: To run this test, the docker host must be able to pull Ollama.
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
    lateinit var ollamaClient: com.rpgmaster.infrastructure.OllamaClient

    @Test
    fun `should run an emergent battle with Celtic Archer, Viking Mage, and a Cyclops`() {
        // Garantir que a imagem do Ollama está baixada no container
        ollama.execInContainer("ollama", "pull", "llama3")
        
        // Since testcontainers downloading/running a model can be extremely slow/heavy,
        // we assume the model is "llama3". If this was a pure CI pipeline, we'd mock, 
        // but the prompt explicitly asked for an Integration Test using Testcontainers.
        
        // Setup Campaign
        val campaign = createCampaignUseCase.execute("Batalha Épica", "llama3")
        assertNotNull(campaign.id)

        // Setup Celtic Archer
        val archerProfile = CharacterProfile(
            identity = Identity("Fiona", "Uma arqueira celta das florestas sagradas."),
            personality = Personality(listOf("Focada", "Ágil", "Desconfiada")),
            goals = Goals("Sobreviver à besta", "Proteger a floresta"),
            beliefs = Beliefs(listOf("A natureza prove", "Magia viking é uma abominação")),
            values = Values(listOf("Coragem", "Precisão")),
            secrets = Secrets(listOf("Tem medo de fogo")),
            fears = Fears(listOf("Ser esmagada")),
            relationships = Relationships(emptyMap())
        )
        val archer = addCharacterUseCase.execute(campaign.id, archerProfile)

        // Setup Viking Mage
        val mageProfile = CharacterProfile(
            identity = Identity("Olaf", "Um mago viking que só fala nórdico antigo."),
            personality = Personality(listOf("Bruto", "Místico", "Impaciente")),
            goals = Goals("Destruir o ciclope", "Provar o poder de Odin"),
            beliefs = Beliefs(listOf("Valhalla aguarda os bravos")),
            values = Values(listOf("Glória", "Poder")),
            secrets = Secrets(listOf("Sua magia falha no escuro")),
            fears = Fears(listOf("Morrer como um covarde")),
            relationships = Relationships(emptyMap())
        )
        val mage = addCharacterUseCase.execute(campaign.id, mageProfile)

        // Setup Cyclops (NPC)
        val cyclopsId = java.util.UUID.randomUUID()
        val newHpMap = campaign.currentWorldSnapshot.combatState.hpMap.toMutableMap()
        newHpMap[cyclopsId] = 40 // Ciclope começa com 40 de HP
        val newCombatState = campaign.currentWorldSnapshot.combatState.copy(hpMap = newHpMap)
        campaign.currentWorldSnapshot = campaign.currentWorldSnapshot.copy(combatState = newCombatState)

        // This test validates the Spring Context, Feign Client configuration, 
        // and Use Case wiring with Testcontainers.
        assertTrue(ollama.isRunning)

        // Loop de combate simulando turnos até a morte do ciclope
        var turnCount = 0
        while ((campaign.currentWorldSnapshot.combatState.hpMap[cyclopsId] ?: 0) > 0 && turnCount < 5) {
            turnCount++
            
            // 1. LLM avalia a intenção dos personagens com base em suas memórias e perfil
            // Nota: Em um teste real CI/CD, isso pode ser lento dependendo do LLM. Aqui demonstramos a arquitetura ponta a ponta.
            val archerIntent = evaluateAgentIntentUseCase.evaluate(archer.id, archer.profile, archer.memoryBank, campaign.ollamaModel)
            val mageIntent = evaluateAgentIntentUseCase.evaluate(mage.id, mage.profile, mage.memoryBank, campaign.ollamaModel)

            // Para que o RuleEngine consiga aplicar dano, precisamos dizer que o alvo é o Ciclope.
            // O UseCase de evaluate gerou a descrição, vamos forçar o targetId para fins de simulação mecânica do teste:
            val archerAttack = archerIntent.copy(targetId = cyclopsId)
            val mageAttack = mageIntent.copy(targetId = cyclopsId)

            // 2. Avança o turno, onde o RuleEngine vai calcular sucesso/falha e aplicar danos na Reality Layer
            // E em seguida, o GenerateTurnNarrativeUseCase vai escrever a prosa daquele turno.
            val finalTurn = advanceTurnUseCase.execute(campaign.id, listOf(archerAttack, mageAttack))
            
            assertNotNull(finalTurn.narrativeText)
            assertTrue(finalTurn.narrativeText!!.isNotBlank())
        }

        // Verificações finais
        val finalHp = campaign.currentWorldSnapshot.combatState.hpMap[cyclopsId] ?: 0
        assertTrue(finalHp <= 0, "O ciclope deveria ter sido derrotado pelo motor de regras.")
        assertTrue(campaign.turns.isNotEmpty(), "A campanha deveria ter registrado os turnos.")
        
        // Verifica se a história geral foi gerada e registrada
        val fullStory = campaign.turns.joinToString("\n") { it.narrativeText ?: "" }
        assertTrue(fullStory.isNotBlank(), "A história completa não deveria estar vazia.")

        // LLM-as-a-Judge: Validar conteúdo narrativo E estilo cinematográfico usando o próprio modelo!
        val validationPrompt = """
            Você é um crítico literário especialista em RPG de mesa e narrativas cinematográficas.
            Analise a seguinte história gerada por um narrador de RPG:
            ---
            $fullStory
            ---
            
            Responda APENAS com um objeto JSON no seguinte formato, sem nenhum texto adicional:
            {"conteudo": "SIM ou NAO", "estilo": "SIM ou NAO"}
            
            Onde:
            - "conteudo" deve ser SIM se a história contém claramente uma batalha entre uma arqueira celta, um mago viking e um ciclope; caso contrário NAO.
            - "estilo" deve ser SIM se o texto foi escrito com estilo CINEMATOGRÁFICO (cenas vívidas, linguagem dinâmica, ritmo de ação, imagens fortes como em um roteiro de cinema ou trailer épico); caso contrário NAO.
        """.trimIndent()

        val validationResponse = ollamaClient.generateIntent(campaign.ollamaModel, validationPrompt)
        val responseUpper = validationResponse.uppercase()
        assertTrue(
            responseUpper.contains("\"CONTEUDO\": \"SIM\"") || responseUpper.contains("\"CONTEUDO\":\"SIM\""),
            "O LLM julgou que a história não contém o conteúdo esperado (batalha entre arqueira celta, mago viking e ciclope). Resposta do juiz: $validationResponse"
        )
        assertTrue(
            responseUpper.contains("\"ESTILO\": \"SIM\"") || responseUpper.contains("\"ESTILO\":\"SIM\""),
            "O LLM julgou que a história não foi escrita com estilo cinematográfico. Resposta do juiz: $validationResponse"
        )
    }
}
