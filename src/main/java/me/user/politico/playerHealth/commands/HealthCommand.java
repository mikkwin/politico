package me.user.politico.playerHealth.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.user.politico.playerHealth.business.HealthService;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

import java.util.logging.Level;

public class HealthCommand implements BasicCommand {
    private final HealthService healthService;
    private final Plugin plugin;

    public HealthCommand(HealthService healthService, Plugin plugin) {
        this.healthService = healthService;
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack stack, String[] args) {
        CommandSender sender = stack.getSender();
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return;
        }

        healthService.getHealth(player).whenComplete((state, error) -> {
            if (error != null) {
                player.sendMessage("Error loading health.");
                plugin.getLogger().log(Level.SEVERE, "Error loading health.", error);
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (state == null || state.isEmpty()) {
                    player.sendMessage("Health not found.");
                    return;
                }

                player.sendMessage("Health: " + state.get().health());
            });
        });
    }

    @Override
    public boolean canUse(CommandSender sender) {
        return sender.isOp() && (sender instanceof Player);
    }

    @Override
    public @Nullable String permission() {
        return "politico.commands.health";
    }
}
