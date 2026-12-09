package me.user.politico.playerHealth.listener;

import me.user.politico.character.event.CharacterCreatedEvent;
import me.user.politico.character.event.CharacterDiedEvent;
import me.user.politico.event.EventDispatcher;
import me.user.politico.playerHealth.business.HealthService;
import org.bukkit.event.EventHandler;

public class CharacterListener {
    HealthService healthService;

    public CharacterListener(EventDispatcher events, HealthService healthService) {
        this.healthService = healthService;

        events.subscribe(
                CharacterDiedEvent.class,
                this::onCharacterDeath
        );
        events.subscribe(
                CharacterCreatedEvent.class,
                this::onCharacterCreated
        );
    }

    @EventHandler
    public void onCharacterDeath(CharacterDiedEvent event) {
        healthService.removeHealth(event.character().playerUuid());
    }

    @EventHandler
    public void onCharacterCreated(CharacterCreatedEvent event) {

        healthService.setHealth(event.character().playerUuid(), 100);
    }
}
