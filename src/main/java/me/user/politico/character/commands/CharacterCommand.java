package me.user.politico.character.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.user.politico.SubCommand;
import me.user.politico.character.CharacterManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.Collection;

/** Opens the character creation GUI. */
public final class CharacterCommand implements BasicCommand {
    private final Collection<SubCommand> subCommandCollection;

    public CharacterCommand(Collection<SubCommand> subCommands) {
        this.subCommandCollection=subCommands;
    }

    @Override
    public void execute(@NonNull CommandSourceStack stack, @NonNull String[] args) {
        CommandSender sender = stack.getSender();
        if (args.length == 0) {
            usage(sender);
            return;
        }

        String requestedName = args[0];

        for (SubCommand subCommand : subCommandCollection) {
            if (!subCommand.name().equalsIgnoreCase(requestedName)) {
                continue;
            }
            if (!sender.isOp() && !sender.hasPermission(subCommand.permission())) {
                sender.sendMessage("You don't have permission to use this command.");
                return;
            }

            String[] subArgs = Arrays.copyOfRange(args, 1, args.length);

            subCommand.execute(stack, subArgs);
            return;
        }
    }

    private void usage(CommandSender sender) {
        StringBuilder message = new StringBuilder();
        message.append("Character help:");
        for (SubCommand subCommand : subCommandCollection) {
            message.append("\n    ").append("/").append("character").append(subCommand.name());
        }
        sender.sendMessage(message.toString());
    }
}
