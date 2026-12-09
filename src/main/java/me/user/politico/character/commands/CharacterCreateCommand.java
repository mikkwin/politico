package me.user.politico.character.commands;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.user.politico.SubCommand;
import me.user.politico.character.CharacterManager;
import me.user.politico.character.business.CharacterService;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

public class CharacterCreateCommand implements SubCommand {
    private final CharacterManager characterManager;
    private final JavaPlugin plugin;

    public CharacterCreateCommand(CharacterManager characterManager, JavaPlugin plugin) {
        this.characterManager = characterManager;
        this.plugin = plugin;
    }

    @Override
    public String name() {
        return "create";
    }

    @Override
    public String permission() {
        return "politico.character.create";
    }

    @Override
    public void execute(@NonNull CommandSourceStack stack, @NonNull String[] args) {
        CommandSender sender = stack.getSender();
        CharacterService service = characterManager.service();
        switch (args.length) {
            case 0 -> noArg(sender, service);
            case 1 -> oneArg(sender, args, service);
            default -> sender.sendMessage("Incorrect number of arguments.");
        }
    }

    private void noArg(CommandSender sender, CharacterService service) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return;
        }

        service.activeCharacter(player.getUniqueId()).whenComplete((character, throwable) -> {
            if (throwable != null) {
                sender.sendMessage("Failed to send command. Contact an admin.");
                throw new RuntimeException(throwable);
            }

            if (character.isPresent()) {
                sender.sendMessage("You already have a character.");
                return;
            }

            characterManager.openCreation(player);
        });
    }

    private void oneArg(CommandSender sender, String[] args, CharacterService service) {
        Player target = plugin.getServer().getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("Player not found.");
            return;
        }
        service.activeCharacter(target.getUniqueId())
                .thenAccept(character -> {
                    if (character.isPresent()) {
                        sender.sendMessage("Player already has a character.");
                        return;
                    }
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        characterManager.openCreation(target);
                    });
                });
    }
}
