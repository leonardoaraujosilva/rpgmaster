package com.rpgmaster.domain.narrative

data class NarrativeStyle(
    val tone: String,
    val vocabularyRestrictions: List<String>,
    val perspective: String,
    val language: String = "Português"
)
