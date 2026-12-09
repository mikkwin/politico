package me.user.politico.character.dto;

import java.util.UUID;
import me.user.politico.character.model.Character;

/** Boundary representation used by character-facing code. */
public record CharacterDto(UUID uuid, UUID playerUuid, String name, String backstory,
                           long createdAt, int lifespanDays, boolean alive, Long diedAt, String deathCause) {
    public static CharacterDto from(Character character) {
        return new CharacterDto(character.uuid(), character.playerUuid(), character.name(), character.backstory(),
                character.createdAt(), character.lifespanDays(), character.isAlive(), character.diedAt(), character.deathCause());
    }
}
