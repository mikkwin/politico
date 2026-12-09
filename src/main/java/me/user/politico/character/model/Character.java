package me.user.politico.character.model;

import java.util.Objects;
import java.util.UUID;

/** Persistent political character identity and lifecycle state. */
public record Character(UUID uuid, UUID playerUuid, int health, String name, String backstory,
                        long createdAt, int lifespanDays, Long diedAt, String deathCause) {
    public Character {
        Objects.requireNonNull(uuid, "uuid");
        Objects.requireNonNull(playerUuid, "playerUuid");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(backstory, "backstory");
        if (lifespanDays < 1) throw new IllegalArgumentException("lifespanDays must be positive");
    }

    public boolean isAlive() { return diedAt == null; }
    public long expiresAt() { return createdAt + lifespanDays * 86_400_000L; }
    public long ageDays(long now) { return Math.max(0, (now - createdAt) / 86_400_000L); }
    public Character die(long time, String cause) {
        return new Character(uuid, playerUuid, health, name, backstory, createdAt, lifespanDays, time, cause);
    }
}
