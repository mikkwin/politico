package me.user.politico.playerHealth.event;

import me.user.politico.character.model.Character;
import org.bukkit.entity.Player;

import java.util.Objects;

public record HealthReachZeroEvent(Player player, long diedAt, String cause) {
    public HealthReachZeroEvent {
        Objects.requireNonNull(player, "Player cannot be null");
        Objects.requireNonNull(cause, "Cause cannot be null");
    }
}
