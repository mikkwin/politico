package me.user.politico.playerHealth.repository;

import me.user.politico.playerHealth.model.HealthState;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface HealthRepositoryInterface {
    CompletableFuture<Optional<HealthState>> getHealth(UUID playerUuid);
    CompletableFuture<Integer> setHealth(UUID playerUuid, HealthState state);
}
