package com.rpgmaster.infrastructure

import com.rpgmaster.domain.character.Character
import com.rpgmaster.domain.character.CharacterRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class InMemoryCharacterRepository : CharacterRepository {
    private val store = mutableMapOf<UUID, Character>()

    override fun save(character: Character): Character {
        store[character.id] = character
        return character
    }

    override fun findById(id: UUID): Character? {
        return store[id]
    }
}
