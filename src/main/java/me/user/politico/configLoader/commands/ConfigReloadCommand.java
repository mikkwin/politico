package me.user.politico.configLoader.commands;

import org.bukkit.command.CommandSender;
import org.jspecify.annotations.NonNull;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.user.politico.configLoader.ConfigLoader;

public class ConfigReloadCommand implements BasicCommand {
    ConfigLoader loader;

    public ConfigReloadCommand(ConfigLoader loader) {
        this.loader = loader;
    }

    @Override
    public void execute(@NonNull CommandSourceStack stack, @NonNull String[] args) {
        CommandSender sender = stack.getSender();
        
        loader.reloadConfigs();
        sender.sendMessage("Configuration files reloaded successfully.");
    }

    @Override
    public String permission() {
        return "politico.config.reload";
    }
}
