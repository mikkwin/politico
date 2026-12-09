package me.user.politico.character.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class CharacterTest {

    @Test
    void calculatesAgeAndExpiryFromCreationTimestamp() {
        UUID uuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();
        long createdAt = 1_700_000_000_000L;

        Character character = new Character(
                uuid,
                playerUuid,
                100,
                "Aster",
                "A founder",
                createdAt,
                5,
                null,
                null
        );

        assertEquals(createdAt + 5L * 86_400_000L, character.expiresAt());
        assertEquals(3L, character.ageDays(createdAt + 3L * 86_400_000L));
        assertTrue(character.isAlive());
    }

    @Test
    void dieMarksTheCharacterAsDead() {
        Character character = new Character(
                UUID.randomUUID(),
                UUID.randomUUID(),
                100,
                "Bryn",
                "A citizen",
                1_700_000_000_000L,
                10,
                null,
                null
        );

        Character dead = character.die(1_700_000_000_000L + 86_400_000L, "OLD_AGE");

        assertFalse(dead.isAlive());
        assertEquals("OLD_AGE", dead.deathCause());
        assertEquals(character.uuid(), dead.uuid());
        assertTrue(character.isAlive());
    }
}
