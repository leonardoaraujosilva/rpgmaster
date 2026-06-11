package com.rpgmaster.domain.narrative

import com.rpgmaster.domain.mechanics.ActionOutcome

interface NarrativeWriter {
    fun write(outcomes: List<ActionOutcome>, style: NarrativeStyle): String
}
