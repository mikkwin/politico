package me.user.politico.playerHealth.business;

import me.user.politico.actionbar.ActionBarManager;
import me.user.politico.event.EventDispatcher;
import me.user.politico.playerHealth.event.CharacterHealthChangeEvent;
import me.user.politico.playerHealth.event.HealthReachZeroEvent;
import me.user.politico.playerHealth.model.HealthState;
import me.user.politico.playerHealth.repository.HealthRepositoryInterface;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class HealthService {
    private final DamageCalculator damageCalculator;
    private final Map<String, HealthState> healthStateCache = new HashMap<>();
    private final HealthRepositoryInterface healthRepository;
    private final EventDispatcher eventDispatcher;
    private final ActionBarManager actionBarManager;

    public HealthService(DamageCalculator damageCalculator, HealthRepositoryInterface healthRepository, ActionBarManager actionBarManager, EventDispatcher eventDispatcher) {
        this.damageCalculator = damageCalculator;
        this.healthRepository = healthRepository;
        this.eventDispatcher = eventDispatcher;
        this.actionBarManager = actionBarManager;
    }

    public void applyHealthChange (Player player, EntityDamageEvent event) {
        double damageDealt = calculateDamage(player, event);
        double health = applyDamage(player, damageDealt);
        eventDispatcher.publish(new CharacterHealthChangeEvent(player, health, event.getCause().toString()));
        player.playHurtAnimation(0);

        if (healthStateCache.get(player.getUniqueId().toString()).health() <= 0) {
            eventDispatcher.publish(new HealthReachZeroEvent(player, System.currentTimeMillis(), event.getCause().toString()));
        }
    }

    public Optional<HealthState> currentHealth(UUID playerId) {
        return Optional.ofNullable(
                healthStateCache.get(playerId.toString())
        );
    }

    private double calculateDamage(Player player, EntityDamageEvent event) {
        EntityDamageEvent.DamageCause cause = event.getCause();
        double damageDealt;

        if (
                cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                || cause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION
        ) {
            damageDealt = event.getDamage();
            damageDealt = damageCalculator.amplifyExplosionDamage(damageDealt);
        } else {
            damageDealt = damageCalculator.calculateDamage(player, event);
        }
        return damageDealt;
    }

    private double applyDamage(Player player, double damage) {
        if (healthStateCache.get(player.getUniqueId().toString()) == null) {
            throw new NullPointerException("Player not found");
        }
        double oldHealth = healthStateCache.get(player.getUniqueId().toString()).health();
        double newHealth = oldHealth - damage;

        healthStateCache.put(player.getUniqueId().toString(), new HealthState(newHealth));
        return newHealth;
    }

    public void shutdown() {
        Bukkit.getOnlinePlayers().forEach(this::saveHealth);
    }

    public void saveHealth(Player player) {
        healthRepository.setHealth(player.getUniqueId(), healthStateCache.get(player.getUniqueId().toString()));
    }

    public CompletableFuture<Optional<HealthState>> getHealth(Player player) {
        return healthRepository.getHealth(player.getUniqueId());
    }

    public CompletableFuture<Optional<HealthState>> getHealth(UUID playerId) {
        return healthRepository.getHealth(playerId);
    }

    public void setHealth(@NotNull UUID uniqueId, double health) {
        healthStateCache.put(uniqueId.toString(), new HealthState(health));
    }

    public void loadHealth(@NotNull UUID playerUUID) {
        if (healthStateCache.containsKey(playerUUID.toString())) {
            return;
        }

        getHealth(playerUUID).whenComplete((health, throwable) -> {
            if (throwable != null) {
                return;
            }

            if (health.isEmpty()) {
                return;
            }

            health.ifPresent(healthState -> healthStateCache.put(playerUUID.toString(), healthState));
        });
    }

    public void removeHealth(UUID uuid) {
        healthStateCache.remove(uuid.toString());
    }
}
