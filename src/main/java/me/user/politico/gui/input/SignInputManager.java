package me.user.politico.gui.input;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import io.papermc.paper.math.Position;
import io.papermc.paper.event.packet.UncheckedSignChangeEvent;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
/** Reusable virtual-sign text input for all Politico subsystems. */
public final class SignInputManager implements Listener {
    private static final long TIMEOUT_TICKS = 20L * 60L * 5L;
    private final JavaPlugin plugin;
    private final Map<UUID, Session> sessions = new ConcurrentHashMap<>();

    public SignInputManager(JavaPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /** Opens a virtual sign editor. Completes with cancellation on timeout or disconnect. Call on the server thread. */
    public CompletableFuture<SignInputResult> requestInput(Player player, String prompt) {
        if (!Bukkit.isPrimaryThread()) {
            CompletableFuture<SignInputResult> result = new CompletableFuture<>();
            Bukkit.getScheduler().runTask(plugin, () -> requestInput(player, prompt)
                    .whenComplete((value, error) -> {
                        if (error != null) result.completeExceptionally(error);
                        else result.complete(value);
                    }));
            return result;
        }
        if (!player.isOnline()) return CompletableFuture.completedFuture(SignInputResult.cancelledResult());
        UUID playerId = player.getUniqueId();
        Session previous = sessions.remove(playerId);
        if (previous != null) previous.finish(SignInputResult.cancelledResult());

        Location location = inputLocation(player);

        var originalData = location.getBlock().getBlockData();
        var signData = Material.OAK_SIGN.createBlockData();

// Show the virtual sign to this player.
        player.sendBlockChange(location, signData);

// Create virtual sign state and set its prompt.
        Sign sign = (Sign) signData.createBlockState();

        sign.getSide(Side.FRONT).line(
                0,
                Component.text(prompt == null ? "Enter text" : prompt)
        );

// Send the sign's text to the client.
        player.sendBlockUpdate(location, sign);

        Session session = new Session(player, location, originalData);
        sessions.put(playerId, session);

        session.timeout = Bukkit.getScheduler().runTaskLater(
                plugin,
                () -> session.finish(SignInputResult.cancelledResult()),
                TIMEOUT_TICKS
        );

        try {
            player.openVirtualSign(Position.block(location), Side.FRONT);
        } catch (RuntimeException exception) {
            session.finish(SignInputResult.cancelledResult());
            session.future.completeExceptionally(exception);
        }
        return session.future;
    }

    @EventHandler
    public void onVirtualSignSubmit(UncheckedSignChangeEvent event) {
        Session session = sessions.get(event.getPlayer().getUniqueId());

        if (session == null) return;

        // Make sure this is the sign belonging to our session.
        if (!event.getEditedBlockPosition().equals(
                Position.block(session.location))) {
            return;
        }

        event.setCancelled(true);

        String text = event.lines().stream()
                .map(PlainTextComponentSerializer.plainText()::serialize)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .reduce((a, b) -> a + " " + b)
                .orElse("")
                .trim();

        session.finish(
                text.isEmpty()
                        ? SignInputResult.cancelledResult()
                        : SignInputResult.submitted(text)
        );
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Session session = sessions.get(event.getPlayer().getUniqueId());
        if (session != null) session.finish(SignInputResult.cancelledResult());
    }

    private Location inputLocation(Player player) {
        Location base = player.getLocation();
        var direction = base.getDirection().normalize();
        int x = base.getBlockX() + (Math.abs(direction.getX()) > 0.5 ? (int) Math.signum(direction.getX()) : 0);
        int z = base.getBlockZ() + (Math.abs(direction.getZ()) > 0.5 ? (int) Math.signum(direction.getZ()) : 0);
        int y = Math.min(base.getWorld().getMaxHeight() - 1, base.getBlockY() + 2);
        return new Location(base.getWorld(), x, y, z);
    }

    private final class Session {
        private final Player player;
        private final Location location;
        private final org.bukkit.block.data.BlockData originalData;
        private final CompletableFuture<SignInputResult> future = new CompletableFuture<>();
        private org.bukkit.scheduler.BukkitTask timeout;
        private boolean finished;

        private Session(Player player, Location location, org.bukkit.block.data.BlockData originalData) {
            this.player = player; this.location = location; this.originalData = originalData;
        }

        private void finish(SignInputResult result) {
            if (finished) return;
            finished = true;
            sessions.remove(player.getUniqueId(), this);
            if (timeout != null) timeout.cancel();
            if (player.isOnline()) {
                player.sendBlockChange(location, originalData);
            }
            future.complete(result);
        }
    }
}
