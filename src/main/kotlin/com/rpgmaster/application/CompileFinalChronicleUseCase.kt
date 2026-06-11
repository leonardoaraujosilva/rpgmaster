package com.rpgmaster.application

import com.rpgmaster.domain.campaign.Turn

import com.rpgmaster.infrastructure.OllamaClient
import org.springframework.stereotype.Service

@Service
class CompileFinalChronicleUseCase(
    private val ollamaClient: OllamaClient
) {
    fun compile(model: String, history: List<Turn>, narratorSheet: String, targetFormat: String): String {
        val prompt = buildCompilationPrompt(history, narratorSheet, targetFormat)
        return ollamaClient.generateNarrative(model, prompt)
    }

    private fun buildCompilationPrompt(history: List<Turn>, narratorSheet: String, targetFormat: String): String {
        val rawLog = StringBuilder()
        history.forEach { turn ->
            rawLog.append("### TURNO ${turn.turnNumber}\n")
            turn.intents.forEach { rawLog.append("- Intenção: Personagem ${it.characterId} -> ${it.description}\n") }
            turn.events.forEach { rawLog.append("- Evento de Sistema: $it\n") }
        }

        return """
            Você é um mestre da literatura universal, especialista em transmídia e capaz de transicionar entre quaisquer mídias, formatos de escrita e estilos com precisão técnica absoluta.
            Sua tarefa é ler o log de dados mecânicos e estruturados abaixo e transformá-lo em uma obra de arte textual completa e coesa, adaptada de forma profunda ao formato solicitado.

            [DADOS BRUTOS DA CAMPANHA]
            ${rawLog.toString()}

            [CONFIGURAÇÃO ESTÉTICA ORIGINAL (FICHA DO NARRADOR)]
            $narratorSheet

            [FORMATO OBRIGATÓRIO DE SAÍDA]
            "$targetFormat"

            [DIRETRIZES DE DECONSTRUÇÃO DO FORMATO SOLICITADO]
            Para o formato especificado acima, você deve aplicar rigorosamente os seguintes quatro pilares de profundidade técnica:
            1. Anatomia Estrutural Estrita: Identifique as regras de layout e divisão nativas desse formato e execute-as ao pé da letra (ex: se exigir atos, capítulos, estrofes verticais, cabeçalhos de cena técnicos, rubricas, transições ou blocos específicos, aplique-os rigorosamente). Nunca entregue uma prosa corrida genérica se a mídia possui estrutura própria.
            2. Foco Psicológico e Sensorial Latente: Explore o fluxo de consciência, monólogos internos, reações psicossomáticas e descrições sensoriais densas (olfato, tato, visão chiaroscuro, audição) que deem peso artístico e profundidade humana aos eventos mecânicos do log.
            3. Dinâmica, Ritmo e Cadência: Ajuste o andamento da escrita, o tamanho das frases, o uso de figuras de linguagem (metáforas, alegorias) ou marcações técnicas de andamento para evocar organicamente o tom estabelecido para a campanha.
            4. Sublimação Orgânica: Absorva os fatos brutos e intenções do log e dilua-os na narrativa de forma natural. As ações devem acontecer como consequência da trama, e não como uma colagem de frases prontas.

            [REGRAS CRUCIAS DE RESTRIÇÃO]
            - NÃO inclua títulos de seções intermediárias baseadas nos turnos do log mecânico, introduções textuais suas, notas de rodapé, resumos ou metatexto explicativo.
            - NÃO use subtítulos em markdown ou blocos de texto gerados por você para dividir o fluxo, a menos que seja uma exigência técnica indissociável do formato solicitado.
            - NÃO replique textualmente frases ou aspas diretas extraídas friamente dos logs de intenção; expresse-as artisticamente.
            - Remova toda e qualquer marcação estrutural que lembre a origem de dados brutos.

            Escreva apenas a peça literária final purificada, extraindo a expressão técnica máxima do formato exigido.
        """.trimIndent()
    }
}