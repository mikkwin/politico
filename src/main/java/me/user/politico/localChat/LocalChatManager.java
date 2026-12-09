package me.user.politico.localChat;

import java.util.Objects;

import me.user.politico.subSystemInterface.CharacterManagerInterface;
import me.user.politico.configLoader.ConfigLoader;
import me.user.politico.localChat.business.LocalChatService;
import me.user.politico.localChat.listener.LocalChatListener;
import me.user.politico.subSystemInterface.LocalChatManagerInterface;
import org.bukkit.Bukkit;
import java.util.UUID;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/** Public entry point for the local chat subsystem; delegates behaviour to its business service. */
public final class LocalChatManager implements LocalChatManagerInterface {
    private final LocalChatService service;

    public LocalChatManager(JavaPlugin plugin, ConfigLoader configLoader, CharacterManagerInterface characterManager) {
        Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(configLoader, "configLoader");
        Objects.requireNonNull(characterManager, "characterManager");

        this.service = new LocalChatService(
                plugin,
                characterManager,
                () -> configLoader.getConfig("local-chat")
        );

        Bukkit.getPluginManager().registerEvents(new LocalChatListener(this), plugin);
    }

    public void reloadSettings() {
        service.reloadSettings();
    }

    @Override
    public boolean isEnabled() {
        return service.isEnabled();
    }

    @Override
    public void handleMessage(UUID senderUuid, Component message) {
        service.handleMessage(senderUuid, message);
    }

    @Override
    public void handleMessage(@NotNull UUID senderUuid, Component message, boolean yelling) {
        service.handleMessage(senderUuid, message, yelling);
    }
}
