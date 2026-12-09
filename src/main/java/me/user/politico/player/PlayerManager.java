package me.user.politico.player;

import java.util.UUID;

import me.user.politico.configLoader.ConfigLoader;
import me.user.politico.event.EventDispatcher;
import me.user.politico.player.business.PlayerService;
import me.user.politico.player.business.PlayerServiceInterface;
import me.user.politico.player.listener.CharacterListener;
import me.user.politico.player.listener.PlayerHealthListener;
import me.user.politico.player.listener.PlayerListener;
import me.user.politico.player.model.Player;
import me.user.politico.player.repository.PlayerRepository;
import me.user.politico.subSystemInterface.CharacterManagerInterface;
import me.user.politico.subSystemInterface.PlayerManagerInterface;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerManager implements PlayerManagerInterface {
    PlayerServiceInterface service;
    CharacterManagerInterface characterManager;
    PlayerHealthListener healthListener;
    CharacterListener characterListener;
    PlayerListener playerListener;

    public PlayerManager(JavaPlugin plugin, CharacterManagerInterface characterManager, EventDispatcher events, ConfigLoader configLoader) {
        this.service = new PlayerService(new PlayerRepository());
        this.characterManager = characterManager;

        this.healthListener = new PlayerHealthListener(events);
        this.playerListener = new PlayerListener(characterManager, events, configLoader.getConfig());
        this.characterListener = new CharacterListener(events, plugin);

        Bukkit.getPluginManager().registerEvents(playerListener, plugin);
    }

    @Override
    public Player loadPlayerData(UUID uuid) {
        return service.getPlayer(uuid);
    }

    @Override
    public Player loadPlayerData(String uuid) {
        return service.getPlayer(uuid);
    }

    @Override
    public void savePlayerData(org.bukkit.entity.Player player) {
        service.savePlayerData(player);
    }
}

