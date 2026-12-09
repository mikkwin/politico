package me.user.politico.player.repository;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import me.user.politico.player.dto.PlayerDto;
import me.user.politico.player.model.Player;

public interface PlayerRepositoryInterface {
    CompletableFuture<Integer> createPlayer(PlayerDto player);

    CompletableFuture<Integer> updatePlayer(PlayerDto player);

    CompletableFuture<Player> readPlayer(String uuid);
    CompletableFuture<Player> readPlayer(UUID uuid);

}
