
package me.user.politico;

import me.user.politico.database.DatabaseExecutor;
import me.user.politico.dependency.CommandContainer;
import me.user.politico.dependency.PluginContainer;
import org.bukkit.plugin.java.JavaPlugin;

import me.user.politico.configLoader.ConfigLoader;
import me.user.politico.configLoader.commands.ConfigReloadCommand;
import me.user.politico.database.DatabaseManager;

public final class Politico extends JavaPlugin {

    // All the functions that need onFunctions must be implemented in their own seperate files. 
    // Politico.java is only for the main plugin class and should not contain any other functionality.
    private ConfigLoader configLoader;
    private PluginContainer pluginContainer;
    private CommandContainer commandContainer;

    @Override
    public void onEnable() {
        // Create and load database
        DatabaseManager.initialize(this);

        configLoader = new ConfigLoader(this);
        pluginContainer = new PluginContainer(this, configLoader);
        commandContainer = new CommandContainer(pluginContainer.characterManager(), pluginContainer.playerHealthManager(), this);

        CommandRegistrar commandRegistrar = new CommandRegistrar(this);
        commandRegistrar.register("reload", new ConfigReloadCommand(configLoader));
        commandRegistrar.register("character", commandContainer.characterCommand());
        commandRegistrar.register("health", commandContainer.healthCommand());

        getLogger().info("Politico has been enabled!");
    }

    public PluginContainer getPluginContainer() {
        return pluginContainer;
    }

    public CommandContainer getCommandContainer() {
        return commandContainer;
    }

    public ConfigLoader getConfigLoader() {
        return configLoader;
    }

    @Override
    public void onDisable() {
        if (pluginContainer != null) {
            pluginContainer.actionBarManager().shutdown();
            pluginContainer.playerHealthManager().service().shutdown();
        }

        DatabaseExecutor.shutdown();
        DatabaseManager.shutdown();

        getLogger().info("Politico has been disabled!");
    }

}
