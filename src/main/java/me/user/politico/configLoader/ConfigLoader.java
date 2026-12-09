package me.user.politico.configLoader;

import java.io.File;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

// This class is responsible for loading and managing the plugin's configuration files.'
// It owns the data and provides methods to access and modify the configuration settings.

public class ConfigLoader {
    private final JavaPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration characterConfig;
    private FileConfiguration damageConfig;
    private FileConfiguration armorConfig;
    private FileConfiguration actionbarConfig;
    private FileConfiguration localChatConfig;
    private FileConfiguration workshopConfig;
    private FileConfiguration recipeConfig;

    public ConfigLoader(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();

        loadConfigs();

        plugin.getLogger().info("Configuration files loaded successfully.");
    }

    public void reloadConfigs() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        characterConfig = ensureAndLoadBundledYaml("character", true);
        damageConfig = ensureAndLoadBundledYaml("damage", true);
        actionbarConfig = ensureAndLoadBundledYaml("actionbar", true);
        armorConfig = ensureAndLoadBundledYaml("armor", false);
        localChatConfig = ensureAndLoadBundledYaml("local-chat", true);
        workshopConfig = ensureAndLoadBundledYaml("workshop", false);
        recipeConfig = ensureAndLoadBundledYaml("recipes", false);
    }

    public FileConfiguration getConfig(String configName) {
        return switch (configName) {
            case "config" -> config;
            case "character" -> characterConfig;
            case "damage" -> damageConfig;
            case "armor" -> armorConfig;
            case "actionbar" -> actionbarConfig;
            case "local-chat" -> localChatConfig;
            case "workshop" -> workshopConfig;
            case "recipes" -> recipeConfig;
            default -> throw new IllegalArgumentException("Invalid config name: " + configName);
        };
    }

    public FileConfiguration getConfig() {
        return config;
    }

    // Loads the main configuration and character configuration files.
    // Remember to add new configuration files to **getconfig()** if you add more in the future.
    private void loadConfigs() {
        config = plugin.getConfig();
        characterConfig = ensureAndLoadBundledYaml("character", true);
        damageConfig = ensureAndLoadBundledYaml("damage", true);
        actionbarConfig = ensureAndLoadBundledYaml("actionbar", true);
        armorConfig = ensureAndLoadBundledYaml("armor", false);
        localChatConfig = ensureAndLoadBundledYaml("local-chat", true);
        workshopConfig = ensureAndLoadBundledYaml("workshop", true);
        recipeConfig = ensureAndLoadBundledYaml("recipes", false);
    }

    private FileConfiguration ensureAndLoadBundledYaml(String configName, boolean required) {
        File destination = new File(plugin.getDataFolder(), configName + ".yml");
        if (!destination.exists()) {
            if (required) {
                plugin.saveResource(configName + ".yml", false);
            } else {
                return new YamlConfiguration();
            }
        }
        return YamlConfiguration.loadConfiguration(destination);
    }
}