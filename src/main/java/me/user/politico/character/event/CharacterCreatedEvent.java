package me.user.politico.character.event;

import java.util.Objects;
import me.user.politico.character.model.Character;
import org.bukkit.entity.Player;

/** Published after a new character has been successfully persisted. */
public record CharacterCreatedEvent(Character character) {
    public CharacterCreatedEvent {
        Objects.requireNonNull(character, "character");
        if (!character.isAlive()) throw new IllegalArgumentException("A newly created character must be alive");
    }
}
