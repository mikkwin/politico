package me.user.politico.actionbar.business;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import me.user.politico.actionbar.model.HudComponent;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Renders dirty players promptly and periodically refreshes every online player's HUD. */
public final class HudRenderer implements Runnable, Listener {
    private final ConcurrentMap<String, HudComponent> components = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue<UUID> dirtyPlayers = new ConcurrentLinkedQueue<>();
    // Accessed only on the server thread.
    private final Map<UUID, Component> lastRendered = new HashMap<>();
    private final HudComposer composer;
    private final long refreshIntervalTicks;
    private long ticksUntilFullRefresh = 0L;
    private final AtomicBoolean fullRefreshRequested = new AtomicBoolean(true);

    public HudRenderer(HudComposer composer, long refreshIntervalTicks) {
        this.composer = composer;
        this.refreshIntervalTicks = refreshIntervalTicks;
    }

    public void register(HudComponent component) {
        if (component.id() == null || component.id().isBlank()) {
            throw new IllegalArgumentException("HUD component id must not be blank");
        }
        components.put(component.id(), component);
        markOnlinePlayersDirty();
    }

    public boolean unregister(String id) {
        boolean removed = components.remove(id) != null;
        if (removed) markOnlinePlayersDirty();
        return removed;
    }

    public boolean contains(String id) {
        return components.containsKey(id);
    }

    /** Thread-safe; rendering is deferred to the server thread. */
    public void markDirty(UUID playerId) {
        dirtyPlayers.add(playerId);
    }

    private void markOnlinePlayersDirty() {
        if (Bukkit.isPrimaryThread()) {
            for (Player player : Bukkit.getOnlinePlayers()) dirtyPlayers.add(player.getUniqueId());
        } else {
            // Avoid accessing Bukkit's player collection off-thread. The next
            // periodic full refresh will include the newly registered component.
            fullRefreshRequested.set(true);
        }
    }

    @Override
    public void run() {
        if (fullRefreshRequested.getAndSet(false) || ticksUntilFullRefresh <= 0L) {
            renderAllOnlinePlayers();
            ticksUntilFullRefresh = refreshIntervalTicks;
            return;
        }
        ticksUntilFullRefresh--;
        renderDirtyPlayers();
    }

    private void renderDirtyPlayers() {
        if (dirtyPlayers.isEmpty()) return;
        Set<UUID> pending = new HashSet<>();
        UUID queuedPlayerId;
        while ((queuedPlayerId = dirtyPlayers.poll()) != null) {
            pending.add(queuedPlayerId);
        }

        List<HudComponent> snapshot = new ArrayList<>(components.values());
        for (UUID playerId : pending) {
            Player player = Bukkit.getPlayer(playerId);
            if (player == null || !player.isOnline()) {
                lastRendered.remove(playerId);
                composer.clearPlayer(playerId);
                continue;
            }
            renderPlayer(player, false, snapshot);
        }
    }

    private void renderAllOnlinePlayers() {
        List<HudComponent> snapshot = new ArrayList<>(components.values());
        Set<UUID> onlineIds = new HashSet<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            onlineIds.add(player.getUniqueId());
            // Force-send even unchanged content: actionbar messages expire client-side.
            renderPlayer(player, true, snapshot);
        }
        lastRendered.keySet().removeIf(uuid -> !onlineIds.contains(uuid));
        dirtyPlayers.removeIf(uuid -> !onlineIds.contains(uuid));
    }

    private void renderPlayer(Player player, boolean forceSend, List<HudComponent> snapshot) {
        try {
            Component rendered = composer.compose(player, snapshot);
            Component previous = lastRendered.get(player.getUniqueId());
            if (forceSend || !rendered.equals(previous)) {
                player.sendActionBar(rendered);
                lastRendered.put(player.getUniqueId(), rendered);
            }
        } catch (RuntimeException exception) {
            Bukkit.getLogger().warning("Could not compose action bar for " + player.getName()
                    + ": " + exception.getMessage());
        }
    }

    /** Forces an immediate render. Must be called on the server thread. */
    public void refresh(Player player) {
        renderPlayer(player, true, new ArrayList<>(components.values()));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        markDirty(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        dirtyPlayers.remove(uuid);
        lastRendered.remove(uuid);
        composer.clearPlayer(uuid);
    }

    public void clearAll() {
        dirtyPlayers.clear();
        lastRendered.clear();
    }
}
