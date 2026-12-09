package me.user.politico.actionbar;

import java.util.Objects;
import java.util.UUID;
import me.user.politico.actionbar.business.HudComposer;
import me.user.politico.actionbar.business.HudRenderer;
import me.user.politico.actionbar.listener.CharacterDamageListener;
import me.user.politico.actionbar.model.DefaultFontMetricsProvider;
import me.user.politico.actionbar.model.HudComponent;
import me.user.politico.actionbar.model.HudLayoutConfig;
import me.user.politico.configLoader.ConfigLoader;
import me.user.politico.event.EventDispatcher;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/** Public entry point for subsystem-owned action-bar components. */
public final class ActionBarManager {
    private static final long DEFAULT_REFRESH_INTERVAL_TICKS = 20L;

    private final JavaPlugin plugin;
    private final DefaultFontMetricsProvider fontMetrics;
    private final HudRenderer renderer;
    private final BukkitTask renderTask;
    private final CharacterDamageListener characterDamageListener;

    public ActionBarManager(JavaPlugin plugin, ConfigLoader configLoader, EventDispatcher eventDispatcher) {
        FileConfiguration config = configLoader.getConfig("actionbar");
        long refresh = config.getLong("refresh-interval-ticks", DEFAULT_REFRESH_INTERVAL_TICKS);

        this(plugin, HudLayoutConfig.defaults(), new DefaultFontMetricsProvider(),
                refresh, eventDispatcher);
    }

    public ActionBarManager(JavaPlugin plugin,
                            HudLayoutConfig layout,
                            DefaultFontMetricsProvider fontMetrics,
                            long refreshIntervalTicks,
                            EventDispatcher eventDispatcher) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        if (refreshIntervalTicks < 1) {
            throw new IllegalArgumentException("refreshIntervalTicks must be at least 1");
        }
        this.fontMetrics = Objects.requireNonNull(fontMetrics, "fontMetrics");
        HudComposer composer = new HudComposer(Objects.requireNonNull(layout, "layout"), this.fontMetrics);
        this.renderer = new HudRenderer(composer, refreshIntervalTicks);

        this.characterDamageListener = new CharacterDamageListener(eventDispatcher, renderer);

        Bukkit.getPluginManager().registerEvents(renderer, plugin);
        // Check the dirty queue every tick; force a complete refresh less often.
        this.renderTask = Bukkit.getScheduler().runTaskTimer(plugin, renderer, 1L, 1L);
    }

    /** Registers a component or replaces the existing component with the same ID. */
    public void register(HudComponent component) {
        renderer.register(Objects.requireNonNull(component, "component"));
    }

    public boolean unregister(String id) {
        return renderer.unregister(Objects.requireNonNull(id, "id"));
    }

    public boolean contains(String id) {
        return renderer.contains(id);
    }

    /** Marks one player's HUD for an update on the next server tick. Thread-safe. */
    public void markDirty(UUID playerId) {
        renderer.markDirty(Objects.requireNonNull(playerId, "playerId"));
    }

    /** Marks all online players' HUDs for an update. */
    public void markAllDirty() {
        if (Bukkit.isPrimaryThread()) {
            Bukkit.getOnlinePlayers().forEach(player -> renderer.markDirty(player.getUniqueId()));
        } else {
            Bukkit.getScheduler().runTask(plugin, this::markAllDirty);
        }
    }

    /** Forces an immediate render for one player. Safe to call asynchronously. */
    public void refresh(Player player) {
        Objects.requireNonNull(player, "player");
        if (Bukkit.isPrimaryThread()) {
            renderer.refresh(player);
        } else {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) renderer.refresh(player);
            });
        }
    }

    public DefaultFontMetricsProvider fontMetrics() {
        return fontMetrics;
    }

    /** Stops scheduled updates and clears the current action bar before shutdown. */
    public void shutdown() {
        renderTask.cancel();
        HandlerList.unregisterAll(renderer);
        if (Bukkit.isPrimaryThread()) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendActionBar(net.kyori.adventure.text.Component.empty());
            }
        }
        renderer.clearAll();
    }
}
