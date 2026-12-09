package me.user.politico.player.listener;

import me.user.politico.character.CharacterManager;
import me.user.politico.configLoader.model.ConfigSettings;
import me.user.politico.event.EventDispatcher;
import me.user.politico.subSystemInterface.CharacterManagerInterface;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

public class PlayerListener implements Listener {
    private final CharacterManagerInterface characterManager;
    private final EventDispatcher eventDispatcher;
    private final ConfigSettings configSettings;
    private static String DEFAULT_MESSAGE = "{character} has joined.";


    public PlayerListener(CharacterManagerInterface manager, EventDispatcher events, FileConfiguration config) {
        this.characterManager = manager;
        this.eventDispatcher = events;
        configSettings = ConfigSettings.fromConfig(config);
    }

    private String replacePlaceholder(String input, String placeholder, String replacement) {
        return input.replace(placeholder, replacement);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.joinMessage(null);
        Player joiner = event.getPlayer();
        String name = characterManager.getCharacterName(joiner.getUniqueId());
        String message = (configSettings.loginMessage() != null && !configSettings.loginMessage().equals(""))
                ? replacePlaceholder(configSettings.loginMessage(), "{character}", name)
                : replacePlaceholder(DEFAULT_MESSAGE, "character", name);

        Bukkit.getOnlinePlayers().forEach(player -> {
            player.sendMessage(MiniMessage.miniMessage().deserialize(message));
        });
    }
}
