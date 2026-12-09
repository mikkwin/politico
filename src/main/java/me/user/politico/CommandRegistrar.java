
package me.user.politico;

import java.util.Objects;

import org.bukkit.plugin.java.JavaPlugin;

import io.papermc.paper.command.brigadier.BasicCommand;

public final class CommandRegistrar {

    private final JavaPlugin plugin;

    public CommandRegistrar(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin);
    }

    public void register(String name, BasicCommand command) {
        Objects.requireNonNull(name, "Command name cannot be null");
        Objects.requireNonNull(command, "Command cannot be null");

        plugin.getLifecycleManager().registerEventHandler(
                io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS,
                event -> event.registrar().register(name, command)
        );
    }
}
