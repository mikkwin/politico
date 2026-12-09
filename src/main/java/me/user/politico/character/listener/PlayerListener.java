package me.user.politico.character.listener;

import me.user.politico.character.CharacterManager;
import me.user.politico.playerHealth.PlayerHealthManager;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerListener implements Listener {
    private final CharacterManager characterManager;
    private final JavaPlugin plugin;

    public PlayerListener(CharacterManager characterManager, JavaPlugin plugin) {
        this.characterManager =  characterManager;
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        characterManager.service()
                .activeCharacter(event.getPlayer().getUniqueId())
                .whenComplete((character, throwable) -> {
                    if (throwable != null) {
                        plugin.getLogger().severe("Could not load character: " + throwable.getMessage());
                        return;
                    }

                    if (character.isEmpty()) {
                        Bukkit.getScheduler().runTask(plugin,
                                () -> characterManager.openCreation(event.getPlayer())
                        );
                    }
                });
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        characterManager.openCreation(event.getPlayer());
    }
}