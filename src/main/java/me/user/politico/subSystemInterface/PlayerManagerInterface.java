package me.user.politico.subSystemInterface;

import java.util.UUID;

import me.user.politico.player.model.Player;

public interface PlayerManagerInterface {
    void savePlayerData(org.bukkit.entity.Player player);
    Player loadPlayerData(UUID uuid);
    Player loadPlayerData(String uuid);
}
