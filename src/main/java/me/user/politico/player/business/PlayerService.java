package me.user.politico.player.business;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Bukkit;
import org.checkerframework.checker.nullness.qual.NonNull;

import me.user.politico.player.dto.PlayerDto;
import me.user.politico.player.model.Player;
import me.user.politico.player.repository.PlayerRepositoryInterface;

public class PlayerService implements PlayerServiceInterface {
    private final PlayerRepositoryInterface repository;

    public PlayerService(PlayerRepositoryInterface repository) {
        this.repository = repository;
    }

    @Override
    public void savePlayerData(org.bukkit.entity.Player player) {
        UUID playerUuid = player.getUniqueId();
        PlayerDto playerData = new PlayerDto(playerUuid, player.getName());

        CompletableFuture<Void> future = repository.readPlayer(playerUuid.toString())
                .thenComposeAsync(dbPlayer -> {
                    if (dbPlayer == null) {
                        return repository.createPlayer(playerData);
                    }
                    return repository.updatePlayer(playerData);
                })
                .thenAcceptAsync(result -> {})
                .exceptionallyAsync(throwable -> {
                    throwable.printStackTrace();
                    return null;
                });

        // Block until synchronous completion
        future.join();
    }

    @Override
    public Player getPlayer(@NonNull UUID uuid) {
        return repository.readPlayer(uuid)
                .thenApply(player -> {
                    if (player == null) {
                        throw new IllegalArgumentException("Player with UUID " + uuid + " not found.");
                    }
                    return player;
                })
                .exceptionally(throwable -> {
                    throwable.printStackTrace();
                    throw new IllegalStateException(throwable);
                })
                .join();
    }

    @Override
    public Player getPlayer(@NonNull String uuid) {
        return repository.readPlayer(uuid)
                .thenApply(player -> {
                    if (player == null) {
                        throw new IllegalArgumentException("Player with UUID " + uuid + " not found.");
                    }
                    return player;
                })
                .exceptionally(throwable -> {
                    throwable.printStackTrace();
                    throw new IllegalStateException(throwable);
                })
                .join();
    }

    @Override
    public void killPlayer(UUID uuid) {
        org.bukkit.entity.Player player = Bukkit.getPlayer(uuid);

        if (player == null) {
            throw new IllegalArgumentException("Player with UUID " + uuid + " not found.");
        }

        if (player.isOnline()) {
            player.setHealth(0.0);
        } else {
            throw new IllegalArgumentException("Player with UUID " + uuid + " not online.");
        }
    }

}
