package me.user.politico.configLoader.model;

import org.bukkit.configuration.file.FileConfiguration;

public record ConfigSettings(
        String loginMessage
) {
    public ConfigSettings(String loginMessage) {
        this.loginMessage = loginMessage;
    }

    public static ConfigSettings fromConfig(FileConfiguration config) {
        return new ConfigSettings(config.getString("login-message"));
    }
}
