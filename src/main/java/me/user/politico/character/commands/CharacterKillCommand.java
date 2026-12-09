package me.user.politico.character.commands;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.user.politico.SubCommand;
import me.user.politico.character.CharacterManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

public class CharacterKillCommand implements SubCommand {

    private JavaPlugin plugin;
    private CharacterManager characterManager;

    private String playerNotFound = "Player not found";

    public CharacterKillCommand(JavaPlugin plugin, CharacterManager characterManager) {
        this.plugin = plugin;
        this.characterManager = characterManager;
    }

    @Override
    public String name() {
        return "kill";
    }

    @Override
    public String permission() {
        return "politico.character.kill";
    }

    @Override
    public void execute(@NonNull CommandSourceStack stack, @NonNull String[] args) {
        CommandSender sender = stack.getSender();
        if (args.length == 0) {
            usage(sender);
            return;
        }

        if (args.length == 1) {
            Player target = plugin.getServer().getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(playerNotFound);
                return;
            }

            characterManager.service().killCharacter(target.getUniqueId(), System.currentTimeMillis(), "Death by higher power");
        }
    }

    private void usage(CommandSender sender) {
        sender.sendMessage("Usage: /character kill <player>");
    }
}
