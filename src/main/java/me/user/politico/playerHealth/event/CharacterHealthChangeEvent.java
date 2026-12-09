package me.user.politico.playerHealth.event;

import org.bukkit.entity.Player;

import java.util.Objects;

public record CharacterHealthChangeEvent (Player player, double health, String cause) {
    public CharacterHealthChangeEvent {
        Objects.requireNonNull(player);
        Objects.requireNonNull(cause);
    }
}
