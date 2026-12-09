package me.user.politico.localChat.model;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

/** Immutable, validated settings snapshot for local chat. */
public record LocalChatSettings(
        boolean enabled,
        int maxPathDistance,
        int maxYellPathDistance,
        List<AcousticDirection> neighbours,
        Set<Material> allowedMaterials,
        Set<Material> blockedMaterials,
        boolean defaultAllowed,
        String prefix
) {
    private static final int MAX_CONFIGURED_PATH_DISTANCE = 64;

    public LocalChatSettings {
        neighbours = List.copyOf(neighbours);
        allowedMaterials = Set.copyOf(allowedMaterials);
        blockedMaterials = Set.copyOf(blockedMaterials);
    }

    public static LocalChatSettings from(FileConfiguration config, Logger logger) {
        boolean enabled = config.getBoolean("local-chat.enabled", true);
        int maxDistance = config.getInt("local-chat.propagation.max-path-distance", 38);
        int maxYellDistance = config.getInt("local-chat.propagation.max-yell-path-distance", 100);
        if (maxDistance < 1 || maxDistance > MAX_CONFIGURED_PATH_DISTANCE) {
            logger.warning("local-chat.propagation.max-path-distance must be between 1 and "
                    + MAX_CONFIGURED_PATH_DISTANCE + "; using 24.");
            maxDistance = 24;
        }

        List<AcousticDirection> directions = parseDirections(
                config.getStringList("local-chat.propagation.neighbours"), logger
        );

        ConfigurationSection blockRules =
                config.getConfigurationSection("local-chat.propagation.block-rules");

        String defaultRule = blockRules == null
                ? "BLOCKED"
                : blockRules.getString("default", "BLOCKED");
        if (!"ALLOW".equalsIgnoreCase(defaultRule) && !"BLOCKED".equalsIgnoreCase(defaultRule)) {
            logger.warning("Invalid local-chat block-rules.default value '" + defaultRule
                    + "'; using BLOCKED.");
        }
        boolean defaultAllowed = "ALLOW".equalsIgnoreCase(defaultRule);

        Set<Material> allowed = parseMaterials(
                blockRules == null ? List.of() : blockRules.getStringList("allow"),
                "allow", logger
        );
        Set<Material> blocked = parseMaterials(
                blockRules == null ? List.of() : blockRules.getStringList("block"),
                "block", logger
        );

        String prefix = config.getString("local-chat.message-format.prefix", "");
        if (prefix == null || prefix.isBlank()) {
            prefix = "[Local]";
        }

        return new LocalChatSettings(
                enabled,
                maxDistance,
                maxYellDistance,
                directions,
                allowed,
                blocked,
                defaultAllowed,
                prefix
        );
    }

    private static List<AcousticDirection> parseDirections(List<String> configured, Logger logger) {
        if (configured == null || configured.isEmpty()) {
            return List.of(AcousticDirection.values());
        }

        EnumSet<AcousticDirection> result = EnumSet.noneOf(AcousticDirection.class);
        for (String value : configured) {
            try {
                AcousticDirection direction = AcousticDirection.valueOf(value.trim().toUpperCase(Locale.ROOT));
                result.add(direction);
                result.add(direction.opposite());
            } catch (IllegalArgumentException exception) {
                logger.warning("Unknown local-chat acoustic direction '" + value + "'; ignoring it.");
            }
        }

        if (result.isEmpty()) {
            logger.warning("No valid local-chat neighbours configured; using six-directional movement.");
            return List.of(AcousticDirection.values());
        }
        return new ArrayList<>(result);
    }

    private static Set<Material> parseMaterials(List<String> configured, String rule, Logger logger) {
        EnumSet<Material> result = EnumSet.noneOf(Material.class);
        for (String value : configured) {
            Material material = Material.matchMaterial(value);
            if (material == null) {
                logger.warning("Unknown material '" + value + "' in local-chat block-rules." + rule
                        + "; ignoring it.");
            } else {
                result.add(material);
            }
        }
        return result;
    }

    /** Explicit block rules override the default; BLOCK takes precedence on conflicting entries. */
    public boolean allows(Material material) {
        if (blockedMaterials.contains(material)) {
            return false;
        }
        if (allowedMaterials.contains(material)) {
            return true;
        }
        return defaultAllowed;
    }
}
