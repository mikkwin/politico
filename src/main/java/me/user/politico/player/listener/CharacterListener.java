package me.user.politico.player.listener;

import me.user.politico.character.event.CharacterDiedEvent;
import me.user.politico.event.EventDispatcher;
import me.user.politico.player.business.PlayerService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.plugin.java.JavaPlugin;

public class CharacterListener {
    private final JavaPlugin plugin;

    public CharacterListener(EventDispatcher eventDispatcher, JavaPlugin plugin) {
        this.plugin = plugin;

        eventDispatcher.subscribe(
                CharacterDiedEvent.class,
                this::onCharacterDeath
        );
    }

    @EventHandler
    public void onCharacterDeath(CharacterDiedEvent event) {
        Player player = Bukkit.getPlayer(event.character().playerUuid());

        if (player == null) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            player.getInventory().clear();
            player.kill();
        });
    }
}
