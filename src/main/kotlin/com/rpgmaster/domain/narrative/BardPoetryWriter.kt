package com.rpgmaster.domain.narrative

import com.rpgmaster.domain.mechanics.ActionOutcome

class BardPoetryWriter : NarrativeWriter {
    override fun write(outcomes: List<ActionOutcome>, style: NarrativeStyle): String {
        return "Bard poetry interpretation of: ${outcomes.size} outcomes in tone ${style.tone}"
    }
}
