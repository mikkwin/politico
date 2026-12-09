package me.user.politico.character;

import me.user.politico.character.business.CharacterService;
import me.user.politico.character.model.Character;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import me.user.politico.character.gui.CharacterCreationGui;
import me.user.politico.character.listener.PlayerHealthListener;
import me.user.politico.character.listener.PlayerListener;
import me.user.politico.character.repository.CharacterRepository;
import me.user.politico.configLoader.ConfigLoader;
import me.user.politico.event.EventDispatcher;
import me.user.politico.gui.GuiManager;
import me.user.politico.subSystemInterface.CharacterManagerInterface;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/** Public entry point for the character subsystem. */
public final class CharacterManager implements CharacterManagerInterface {
    private final CharacterService service;
    private final CharacterCreationGui creationGui;
    private final PlayerHealthListener healthListener;
    private final JavaPlugin plugin;

    public CharacterManager(JavaPlugin plugin, ConfigLoader configLoader, GuiManager guiManager, EventDispatcher events) {
        this.plugin=plugin;

        var config=configLoader.getConfig("character");
        int min=config.getInt("characters.minAge",25),
                max=config.getInt("characters.maxAge",35);

        if(min<1 || max<min) throw new IllegalArgumentException("character.yml requires 1 <= characters.minAge <= characters.maxAge");

        CharacterRepository repository=new CharacterRepository();

        repository.initialize();

        this.service=new CharacterService(repository,min,max, events);
        this.healthListener = new PlayerHealthListener(service, events);
        this.creationGui=new CharacterCreationGui(guiManager,service,configLoader,plugin);

        Bukkit.getPluginManager().registerEvents(new PlayerListener(this, plugin), plugin);

        // Expiry is checked once per minute. Timestamps are persisted, so downtime does not pause aging.
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            try {
                service.expireCharacters(System.currentTimeMillis()).whenComplete((expired, error) -> {
                    if(!expired.isEmpty()) Bukkit.getScheduler().runTask(plugin, () -> expired.forEach(ch -> {
                        Player player=Bukkit.getPlayer(ch.playerUuid());
                        if(player!=null) player.sendMessage("Your character " + ch.name() + " has died of old age.");
                        plugin.getLogger().info("Character " + ch.uuid() + " (" + ch.name() + ") died of old age.");
                    }));
                });
            } catch(Exception e) { plugin.getLogger().severe("Character expiry check failed: " + e.getMessage()); }
        }, 20L, 1200L);
    }

    @Override
    public void openCreation(Player player) { creationGui.open(player); }

    @Override
    public CharacterService service() { return service; }

    @Override
    public CompletableFuture<Optional<Character>> activeCharacter(UUID playerUuid) {
        return service.activeCharacter(playerUuid);
    }

    @Override
    public String getCharacterName(@NotNull UUID uniqueId) {
        try {
            return service.getCharacterName(uniqueId);
        } catch(Exception e) {
            throw new RuntimeException(e);
        }
    }
}
