package me.user.politico.player.listener;

import me.user.politico.event.EventDispatcher;
import me.user.politico.playerHealth.event.HealthReachZeroEvent;
import org.bukkit.event.EventHandler;

public class PlayerHealthListener {

    public PlayerHealthListener(EventDispatcher eventDispatcher) {

        eventDispatcher.subscribe(
                HealthReachZeroEvent.class,
                this::onZeroHealth
        );
    }

    @EventHandler
    public void onZeroHealth(HealthReachZeroEvent event) {
        event.player().sendMessage("Waddafuck");
    }
}
