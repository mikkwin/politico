package me.user.politico.localChat.business;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.logging.Level;

import me.user.politico.character.model.Character;
import me.user.politico.localChat.model.AcousticPosition;
import me.user.politico.localChat.model.LocalChatSettings;
import me.user.politico.subSystemInterface.CharacterManagerInterface;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.NotNull;

/** Owns local chat character resolution, acoustic recipient discovery, and delivery. */
public final class LocalChatService {
    private static final int CLEAR_MESSAGE_RGB = 0xE0E0E0;
    private static final int FAINT_MESSAGE_RGB = 0x555555;

    private final JavaPlugin plugin;
    private final CharacterManagerInterface characterManager;
    private final java.util.function.Supplier<FileConfiguration> configSupplier;
    private final AcousticPathfinder pathfinder = new AcousticPathfinder();
    private volatile LocalChatSettings cachedSettings;

    public LocalChatService(
            JavaPlugin plugin,
            CharacterManagerInterface characterManager,
            java.util.function.Supplier<FileConfiguration> configSupplier
    ) {
        this.plugin = plugin;
        this.characterManager = characterManager;
        this.configSupplier = configSupplier;
        reloadSettings();
    }

    public boolean isEnabled() {
        return cachedSettings.enabled();
    }

    /** Refreshes the immutable settings snapshot after the administrator reloads configuration. */
    public synchronized void reloadSettings() {
        FileConfiguration current = configSupplier.get();
        cachedSettings = LocalChatSettings.from(current, plugin.getLogger());
    }

    private LocalChatSettings settings() {
        return cachedSettings;
    }

    /**
     * Called after AsyncChatEvent has been cancelled. Character lookup is asynchronous;
     * all world inspection and message delivery are scheduled onto the server thread.
     */
    public void handleMessage(UUID senderUuid, Component message, boolean yelling) {
        LocalChatSettings settings = settings();
        if (!settings.enabled()) {
            return;
        }

        characterManager.activeCharacter(senderUuid).whenComplete((character, error) ->
                Bukkit.getScheduler().runTask(plugin, () ->
                        processResolvedMessage(senderUuid, message, settings, character, yelling, error)
                )
        );
    }

    private void processResolvedMessage(
            UUID senderUuid,
            Component message,
            LocalChatSettings settings,
            Optional<Character> character,
            boolean yelling,
            Throwable error
    ) {
        Player sender = Bukkit.getPlayer(senderUuid);
        if (sender == null || !sender.isOnline()) {
            return;
        }

        if (error != null) {
            plugin.getLogger().log(Level.SEVERE,
                    "Could not resolve the active character for local chat from " + senderUuid, error);
            sender.sendMessage(Component.text("Your character could not be loaded. Please try again.",
                    NamedTextColor.RED));
            return;
        }

        if (character == null || character.isEmpty()
                || !character.get().isAlive()
                || character.get().expiresAt() <= System.currentTimeMillis()) {
            sender.sendMessage(Component.text("You need an active character to use local chat.",
                    NamedTextColor.RED));
            return;
        }

        deliver(sender, character.get(), message, settings, yelling);
    }

    private void deliver(Player sender, Character character, Component message, LocalChatSettings settings, boolean yelling) {
        World world = sender.getWorld();
        AcousticPosition origin = position(sender.getEyeLocation());
        Map<AcousticPosition, List<Player>> potentialRecipients = new HashMap<>();
        addCandidate(potentialRecipients, sender, origin);

        int distance = yelling ? settings.maxYellPathDistance() : settings().maxPathDistance();

        // Broad-phase entity query only. Manhattan distance and acoustic reachability are
        // determined below using block coordinates, so no Euclidean cutoff is applied here.
        for (Entity entity : world.getNearbyEntities(
                sender.getBoundingBox().expand(distance + 1.0),
                candidate -> candidate instanceof Player
        )) {
            if (!(entity instanceof Player candidate) || candidate.getUniqueId().equals(sender.getUniqueId())) {
                continue;
            }
            addCandidate(potentialRecipients, candidate, position(candidate.getEyeLocation()));
        }

        AcousticBlockRules blockRules = new AcousticBlockRules(world, settings);
        // Cache by block position so players sharing an eye block require only one search.
        Map<AcousticPosition, OptionalInt> pathDistances = new HashMap<>();
        Map<AcousticPosition, Boolean> traversabilityCache = new HashMap<>();
        Component formattedPrefix = Component.text(character.name(), NamedTextColor.YELLOW)
                .append(Component.text(": ", NamedTextColor.GRAY));

        for (Map.Entry<AcousticPosition, List<Player>> entry : potentialRecipients.entrySet()) {
            AcousticPosition receiverPosition = entry.getKey();
            int minimumPossibleDistance = manhattanDistance(origin, receiverPosition);
            if (minimumPossibleDistance > distance) {
                continue;
            }

            OptionalInt pathDistance = pathDistances.computeIfAbsent(receiverPosition, target ->
                    pathfinder.findPathDistance(
                            origin,
                            target,
                            distance,
                            settings.neighbours(),
                            position -> traversabilityCache.computeIfAbsent(position, blockRules::isTraversable)
                    )
            );
            if (pathDistance.isEmpty()) {
                continue;
            }

            TextColor messageColor = colorForDistance(pathDistance.getAsInt(), distance);
            Component recipientMessage = formattedPrefix.append(message.color(messageColor));
            for (Player recipient : entry.getValue()) {
                if (recipient.isOnline() && recipient.getWorld().equals(world)) {
                    recipient.sendMessage(recipientMessage);
                }
            }
        }
    }

    private static void addCandidate(
            Map<AcousticPosition, List<Player>> recipients,
            Player player,
            AcousticPosition position
    ) {
        recipients.computeIfAbsent(position, ignored -> new ArrayList<>()).add(player);
    }

    private static AcousticPosition position(Location location) {
        return new AcousticPosition(
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
    }

    private static int manhattanDistance(AcousticPosition first, AcousticPosition second) {
        return Math.abs(first.x() - second.x())
                + Math.abs(first.y() - second.y())
                + Math.abs(first.z() - second.z());
    }

    /** Maps the shortest path distance to a grayscale value: nearby is light, the edge is dark. */
    private static TextColor colorForDistance(int pathDistance, int maxPathDistance) {
        double clarity = 1.0 - Math.min(1.0, (double) pathDistance / maxPathDistance);
        int red = interpolateChannel((CLEAR_MESSAGE_RGB >> 16) & 0xFF,
                (FAINT_MESSAGE_RGB >> 16) & 0xFF, clarity);
        int green = interpolateChannel((CLEAR_MESSAGE_RGB >> 8) & 0xFF,
                (FAINT_MESSAGE_RGB >> 8) & 0xFF, clarity);
        int blue = interpolateChannel(CLEAR_MESSAGE_RGB & 0xFF,
                FAINT_MESSAGE_RGB & 0xFF, clarity);
        return TextColor.color((red << 16) | (green << 8) | blue);
    }

    private static int interpolateChannel(int clear, int faint, double clarity) {
        return (int) Math.round(faint + (clear - faint) * clarity);
    }

    public void handleMessage(@NotNull UUID senderUuid, Component message) {
        handleMessage(senderUuid, message, false);
    }
}
