package me.user.politico.character.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import me.user.politico.character.model.Character;
import org.jetbrains.annotations.NotNull;

public interface CharacterRepositoryInterface {
    void initialize();
    CompletableFuture<Integer> save(Character character);
    CompletableFuture<Optional<Character>> findAliveByPlayer(UUID playerUuid);
    CompletableFuture<Optional<Character>> findById(UUID characterUuid);
    CompletableFuture<List<Character>> findAlive();
    CompletableFuture<List<Character>> findExpired(long now);
    CompletableFuture<Integer> markDead(UUID characterUuid, long diedAt, String cause);

    CompletableFuture<Optional<String>> getCharacterName(@NotNull UUID playerUUID);
}
