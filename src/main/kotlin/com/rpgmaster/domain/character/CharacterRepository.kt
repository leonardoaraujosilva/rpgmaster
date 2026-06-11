package com.rpgmaster.domain.character

import java.util.UUID

interface CharacterRepository {
    fun save(character: Character): Character
    fun findById(id: UUID): Character?
}
