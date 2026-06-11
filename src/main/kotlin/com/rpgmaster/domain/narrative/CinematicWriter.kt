package com.rpgmaster.domain.narrative

import com.rpgmaster.domain.mechanics.ActionOutcome

class CinematicWriter : NarrativeWriter {
    override fun write(outcomes: List<ActionOutcome>, style: NarrativeStyle): String {
        // Here we would typically call the LLM passing the outcomes and the style
        // For now, it represents the strategy implementation.
        return "Cinematic rendering of: ${outcomes.size} outcomes in tone ${style.tone}"
    }
}
