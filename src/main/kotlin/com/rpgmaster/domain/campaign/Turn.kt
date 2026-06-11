package com.rpgmaster.domain.campaign

import com.rpgmaster.domain.mechanics.ActionIntent
import com.rpgmaster.domain.mechanics.ActionResolution
import com.rpgmaster.domain.mechanics.ActionOutcome
import java.util.UUID

data class Turn(
    val turnNumber: Int,
    val participantIds: List<UUID> = emptyList(),
    val intents: List<ActionIntent> = emptyList(),
    val resolutions: List<ActionResolution> = emptyList(),
    val outcomes: List<ActionOutcome> = emptyList(),
    val events: List<String> = emptyList(),
    val narrativeText: String? = null,
    val stateSnapshotBefore: WorldSnapshot? = null,
    val stateSnapshotAfter: WorldSnapshot? = null
)