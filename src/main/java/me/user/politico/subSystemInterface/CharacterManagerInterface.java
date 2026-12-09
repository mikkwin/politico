package me.user.politico.subSystemInterface;

import me.user.politico.character.business.CharacterService;
import me.user.politico.character.model.Character;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface CharacterManagerInterface {

    void openCreation(Player player);
    CharacterService service();
    CompletableFuture<Optional<Character>> activeCharacter(UUID playerUuid);

    String getCharacterName(@NotNull UUID uniqueId);
}
