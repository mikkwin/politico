package me.user.politico.player.business;

import java.util.UUID;

import org.checkerframework.checker.nullness.qual.NonNull;
import me.user.politico.player.model.Player;

public interface PlayerServiceInterface {
    void savePlayerData(org.bukkit.entity.Player player);
    Player getPlayer(@NonNull UUID uuid);
    Player getPlayer(@NonNull String uuid);

    void killPlayer(UUID uuid);
}
