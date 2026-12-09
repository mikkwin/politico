package me.user.politico.dependency;

import io.papermc.paper.command.brigadier.BasicCommand;
import me.user.politico.character.CharacterManager;
import me.user.politico.character.commands.CharacterCommand;
import me.user.politico.character.commands.CharacterCreateCommand;
import me.user.politico.character.commands.CharacterKillCommand;
import me.user.politico.playerHealth.PlayerHealthManager;
import me.user.politico.playerHealth.commands.HealthCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class CommandContainer {
    private final BasicCommand characterCommand;
    private final BasicCommand healthCommand;

    public CommandContainer(CharacterManager characterManager, PlayerHealthManager playerHealthManager, JavaPlugin plugin) {
        healthCommand = new HealthCommand(playerHealthManager.service(), plugin);

        characterCommand = new CharacterCommand(
                new ArrayList<>(
                        List.of(
                                new CharacterCreateCommand(characterManager, plugin),
                                new CharacterKillCommand(plugin, characterManager)
                        )
                )
        );
    }

    public BasicCommand characterCommand() {
        return characterCommand;
    }
    public BasicCommand healthCommand() {
        return healthCommand;
    }
}
