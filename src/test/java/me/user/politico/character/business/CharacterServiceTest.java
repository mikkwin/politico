package me.user.politico.character.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import me.user.politico.character.event.CharacterDiedEvent;
import me.user.politico.character.model.Character;
import me.user.politico.character.repository.CharacterRepositoryInterface;
import me.user.politico.event.EventDispatcher;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

class CharacterServiceTest {

    @Test
    void killCharacterMarksCharacterDeadAndPublishesDeathEvent() {
        FakeCharacterRepository repository = new FakeCharacterRepository();
        EventDispatcher events = new EventDispatcher(java.util.logging.Logger.getLogger("test"));
        CharacterService service = new CharacterService(repository, 5, 10, events);

        UUID playerUuid = UUID.randomUUID();
        UUID characterUuid = UUID.randomUUID();
        Character character = new Character(characterUuid, playerUuid, 100, "Bryn", "Citizen", 1_700_000_000_000L, 6, null, null);
        repository.save(character).join();

        final String[] cause = new String[1];
        events.subscribe(CharacterDiedEvent.class, event -> cause[0] = event.character().deathCause());

        service.killCharacter(playerUuid, 1_700_000_000_000L + 86_400_000L, "OLD_AGE").join();

        assertEquals("OLD_AGE", cause[0]);
        assertFalse(repository.findAliveByPlayer(playerUuid).join().isPresent());
    }

    @Test
    void expireCharactersReturnsOnlyCharactersPastTheirExpiry() {
        FakeCharacterRepository repository = new FakeCharacterRepository();
        EventDispatcher events = new EventDispatcher(java.util.logging.Logger.getLogger("test"));
        CharacterService service = new CharacterService(repository, 5, 10, events);

        UUID playerUuid = UUID.randomUUID();
        Character alive = new Character(UUID.randomUUID(), playerUuid, 100, "Alive", "Still active", 1_700_000_000_000L, 10, null, null);
        Character expired = new Character(UUID.randomUUID(), UUID.randomUUID(), 100, "Expired", "Should die", 1_700_000_000_000L, 5, null, null);
        repository.save(alive).join();
        repository.save(expired).join();

        List<Character> expiredCharacters = service.expireCharacters(1_700_000_000_000L + 6L * 86_400_000L).join();

        assertEquals(1, expiredCharacters.size());
        assertEquals("Expired", expiredCharacters.get(0).name());
    }

    @Test
    void creationValidationRejectsBlankOrOversizedNames() {
        CharacterService service = new CharacterService(new FakeCharacterRepository(), 5, 10, new EventDispatcher(java.util.logging.Logger.getLogger("test")));

        assertFalse(service.isValidCreationSession("", "Strong", 0, 2));
        assertFalse(service.isValidCreationSession("LongerName123", "Valid", 0, 2));
        assertTrue(service.isValidCreationSession("Valid", "Name", 0, 2));
    }

    private static final class FakeCharacterRepository implements CharacterRepositoryInterface {
        private final java.util.List<Character> saved = new java.util.ArrayList<>();

        @Override
        public void initialize() {
        }

        @Override
        public CompletableFuture<Integer> save(Character character) {
            saved.add(character);
            return CompletableFuture.completedFuture(1);
        }

        @Override
        public CompletableFuture<Optional<Character>> findAliveByPlayer(UUID playerUuid) {
            return CompletableFuture.completedFuture(saved.stream()
                    .filter(ch -> ch.playerUuid().equals(playerUuid) && ch.isAlive())
                    .reduce((first, second) -> second));
        }

        @Override
        public CompletableFuture<Optional<Character>> findById(UUID characterUuid) {
            return CompletableFuture.completedFuture(saved.stream().filter(ch -> ch.uuid().equals(characterUuid)).findFirst());
        }

        @Override
        public CompletableFuture<List<Character>> findAlive() {
            return CompletableFuture.completedFuture(saved.stream().filter(Character::isAlive).toList());
        }

        @Override
        public CompletableFuture<List<Character>> findExpired(long now) {
            return CompletableFuture.completedFuture(saved.stream()
                    .filter(Character::isAlive)
                    .filter(ch -> ch.expiresAt() <= now)
                    .toList());
        }

        @Override
        public CompletableFuture<Integer> markDead(UUID characterUuid, long diedAt, String cause) {
            for (int i = 0; i < saved.size(); i++) {
                Character ch = saved.get(i);
                if (ch.uuid().equals(characterUuid) && ch.isAlive()) {
                    saved.set(i, ch.die(diedAt, cause));
                    return CompletableFuture.completedFuture(1);
                }
            }
            return CompletableFuture.completedFuture(0);
        }

        @Override
        public CompletableFuture<Optional<String>> getCharacterName(@NotNull UUID playerUUID) {
            return null;
        }
    }
}
