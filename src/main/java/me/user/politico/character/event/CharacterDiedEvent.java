package me.user.politico.character.event;

import java.util.Objects;
import me.user.politico.character.model.Character;

/** Published after a character's death has been successfully persisted. */
public record CharacterDiedEvent(Character character) {
    public CharacterDiedEvent {
        Objects.requireNonNull(character, "character");
        if (character.isAlive()) throw new IllegalArgumentException("A dead character is required");
    }
}
