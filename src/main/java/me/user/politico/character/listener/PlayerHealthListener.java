package me.user.politico.character.listener;

import me.user.politico.character.business.CharacterService;
import me.user.politico.event.EventDispatcher;
import me.user.politico.playerHealth.event.HealthReachZeroEvent;
import org.bukkit.event.EventHandler;

public class PlayerHealthListener {
    private final CharacterService characterService;

    public PlayerHealthListener(CharacterService characterService, EventDispatcher eventDispatcher) {
        this.characterService = characterService;

        eventDispatcher.subscribe(
                HealthReachZeroEvent.class,
                this::onZeroHealth
        );
    }

    @EventHandler
    public void onZeroHealth(HealthReachZeroEvent event) {
        characterService.killCharacter(event.player().getUniqueId(), event.diedAt(), event.cause());
    }
}
