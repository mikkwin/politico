package me.user.politico.character.business;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadLocalRandom;

import me.user.politico.character.event.CharacterCreatedEvent;
import me.user.politico.character.event.CharacterDiedEvent;
import me.user.politico.character.model.Character;
import me.user.politico.character.repository.CharacterRepositoryInterface;
import me.user.politico.event.EventDispatcher;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

/** Owns character creation rules and lifecycle transitions. */
public final class CharacterService {
    private final CharacterRepositoryInterface repository;
    private final int minAgeDays;
    private final int maxAgeDays;
    private final EventDispatcher events;
    private Map<UUID, String> characterNameCash;

    public CharacterService(CharacterRepositoryInterface repository, int minAgeDays, int maxAgeDays, EventDispatcher events) {
        if (minAgeDays < 1 || maxAgeDays < minAgeDays) throw new IllegalArgumentException("Require 1 <= minAge <= maxAge");

        this.repository = repository;
        this.minAgeDays = minAgeDays;
        this.maxAgeDays = maxAgeDays;
        this.events = events;
        this.characterNameCash = new HashMap<>();
    }
    public CompletableFuture<Optional<Character>> activeCharacter(UUID playerUuid) {
        return repository.findAliveByPlayer(playerUuid);
    }

    public CompletableFuture<Integer> create(UUID playerUuid, String name, String backstory) {

       return repository.findAliveByPlayer(playerUuid)
                .thenCompose(existing -> {
                    if (existing.isPresent()) {
                        return CompletableFuture.failedFuture(new IllegalStateException("Character already exists"));
                    }
                    int lifespan = ThreadLocalRandom.current().nextInt(minAgeDays, maxAgeDays + 1);

                    Character character = new Character(
                            UUID.randomUUID(),
                            playerUuid,
                            100,
                            name,
                            backstory,
                            System.currentTimeMillis(),
                            lifespan,
                            null,
                            null
                    );

                    return repository.save(character).thenApply(rows -> {
                        if (rows > 0) events.publish(new CharacterCreatedEvent(character));
                        return rows;
                    });
                });
    }

    public CompletableFuture<List<Character>> expireCharacters(long now) {
        String cause = "OLD_AGE";

        return repository.findExpired(now).thenCompose(expired -> {
            List<CompletableFuture<Integer>> deathUpdates =
                    expired.stream()
                            .map(character ->
                                repository.markDead(
                                        character.uuid(), now, cause
                                )
                                        .thenApply(updatedRows -> {
                                            if (updatedRows > 0) {
                                                events.publish(new CharacterDiedEvent(character.die(now, cause)));
                                            }
                                            return updatedRows;
                                        })
                            ).toList();

            CompletableFuture<Void> allDeaths =
                    CompletableFuture.allOf(
                            deathUpdates.toArray(
                                    new CompletableFuture[0]
                            )
                    );
            return allDeaths.thenApply(ignored -> expired);
        });
    }

    public CompletableFuture<Void> killCharacter(UUID playerUuid, long diedAt, String cause) {
        return activeCharacter(playerUuid).thenCompose(character -> {
            if (character.isEmpty()) {
                return CompletableFuture.completedFuture(null);
            }

            Character characterToKill = character.get();

            return repository.markDead(characterToKill.uuid(), diedAt, cause).thenApply(updatedRows -> {
                if (updatedRows > 0) {
                    events.publish(new CharacterDiedEvent(characterToKill.die(diedAt, cause)));
                }
                return null;
            });
        });
    }

    public boolean isValidCreationSession(String firstname, String surname, int selectedBackstory, int backstoryItemsSize) {
        boolean validName = verifyCharacterName(firstname, surname);
        boolean validBackstory =
                selectedBackstory >= 0
                && selectedBackstory < backstoryItemsSize;
        return validName && validBackstory;
    }

    public boolean verifyCharacterName(String firstname, String surname) {
        return firstname != null
                && surname != null
                && !firstname.isBlank()
                && !surname.isBlank()
                && firstname.length() <= 10
                && surname.length() <= 10;
    }

    public String getCharacterName(@NotNull UUID playerUUID) throws ExecutionException, InterruptedException {
        if (!characterNameCash.containsKey(playerUUID)) {
            characterNameCash.put(playerUUID, repository.getCharacterName(playerUUID).get().get());
        }

        return characterNameCash.get(playerUUID);
    }
}
