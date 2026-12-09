package me.user.politico.actionbar.business;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import me.user.politico.actionbar.model.FontMetricsProvider;
import me.user.politico.actionbar.model.HudComponent;
import me.user.politico.actionbar.model.HudLayoutConfig;
import me.user.politico.actionbar.model.HudPosition;
import me.user.politico.actionbar.model.HudRegion;
import me.user.politico.actionbar.model.TextMetrics;
import org.bukkit.entity.Player;

/** Turns independent HUD components into one bounded, single-line Adventure component. */
public final class HudComposer {
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();
    private final HudLayoutConfig layout;
    private final FontMetricsProvider metrics;
    private final Map<String, Integer> cycleFrames = new HashMap<>();

    public HudComposer(HudLayoutConfig layout, FontMetricsProvider metrics) {
        this.layout = layout;
        this.metrics = metrics;
    }

    public Component compose(Player player, List<HudComponent> components) {
        EnumMap<HudPosition, List<Component>> renderedRegions = new EnumMap<>(HudPosition.class);
        EnumMap<HudPosition, Integer> regionAdvances = new EnumMap<>(HudPosition.class);

        for (HudPosition position : HudPosition.values()) {
            HudRegion region = layout.region(position);
            List<HudComponent> matching = components.stream()
                    .filter(component -> component.position() == position)
                    .sorted(Comparator.comparingInt(HudComponent::priority).reversed())
                    .toList();
            List<Component> visible = new ArrayList<>();
            int used = 0;
            for (HudComponent hudComponent : matching) {
                Component original = hudComponent.render(player);
                if (original == null) continue;
                String serialized = PLAIN.serialize(original);
                String plain = serialized.replace('\n', ' ').replace('\r', ' ');
                if (plain.isEmpty()) continue;
                boolean normalizedNewlines = !plain.equals(serialized);
                int separatorWidth = visible.isEmpty() ? 0 : metrics.measure(" ", false).advance();
                int available = region.width() - used - separatorWidth;
                if (available <= 0) continue;

                TextMetrics measured = metrics.measure(plain, false);
                Component chosen;
                int chosenWidth;
                if (fits(measured, available)) {
                    chosen = normalizedNewlines ? Component.text(plain) : original;
                    chosenWidth = Math.max(0, measured.advance());
                } else {
                    switch (hudComponent.overflowPolicy()) {
                        case HIDE -> { continue; }
                        case TRUNCATE -> {
                            String truncated = fitPrefix(plain, available, hudComponent.ellipsis());
                            if (truncated.isEmpty()) continue;
                            chosen = Component.text(truncated);
                            chosenWidth = Math.max(0, metrics.measure(truncated, false).advance());
                        }
                        case CYCLE -> {
                            List<String> frames = splitFrames(plain, available);
                            if (frames.isEmpty()) continue;
                            String key = player.getUniqueId() + ":" + hudComponent.id();
                            int frame = cycleFrames.getOrDefault(key, 0);
                            chosen = Component.text(frames.get(frame % frames.size()));
                            chosenWidth = Math.max(0, metrics.measure(frames.get(frame % frames.size()), false).advance());
                            cycleFrames.put(key, (frame + 1) % frames.size());
                        }
                        default -> throw new IllegalStateException("Unhandled overflow policy");
                    }
                }
                visible.add(chosen);
                used += separatorWidth + chosenWidth;
            }
            renderedRegions.put(position, visible);
            regionAdvances.put(position, used);
        }

        Component result = Component.empty();
        int cursor = 0;
        for (HudPosition position : HudPosition.values()) {
            HudRegion region = layout.region(position);
            List<Component> content = renderedRegions.get(position);
            int contentWidth = regionAdvances.get(position);
            if (content.isEmpty()) continue;
            int targetX = switch (position) {
                case LEFT -> region.startX();
                case CENTER -> region.startX() + Math.max(0, (region.width() - contentWidth) / 2);
                case RIGHT -> region.endX() - contentWidth;
            };
            targetX = Math.max(region.startX(), targetX);
            if (targetX < cursor) {
                // Regions are validated as non-overlapping. If content cannot fit between them,
                // omit this region rather than allowing it to spill into the previous one.
                continue;
            }
            String padding = metrics.spacer(targetX - cursor);
            result = result.append(Component.text(padding));
            cursor += metrics.measure(padding, false).advance();
            for (int i = 0; i < content.size(); i++) {
                if (i > 0) result = result.append(Component.text(" "));
                result = result.append(content.get(i));
            }
            cursor += contentWidth;
        }
        return result;
    }

    public void clearPlayer(UUID playerId) {
        String prefix = playerId + ":";
        cycleFrames.keySet().removeIf(key -> key.startsWith(prefix));
    }

    private boolean fits(TextMetrics metrics, int width) {
        return metrics.advance() >= 0 && metrics.minX() >= 0 && metrics.maxX() <= width;
    }

    private String fitPrefix(String text, int width, String ellipsis) {
        int ellipsisWidth = metrics.measure(ellipsis, false).advance();
        int target = ellipsisWidth <= width ? width - ellipsisWidth : width;
        StringBuilder result = new StringBuilder();
        for (int offset = 0; offset < text.length();) {
            int cp = text.codePointAt(offset);
            String next = new String(Character.toChars(cp));
            String candidate = result + next;
            if (!fits(metrics.measure(candidate, false), target)) break;
            result.append(next);
            offset += Character.charCount(cp);
        }
        if (result.isEmpty()) return "";
        if (ellipsisWidth <= width) result.append(ellipsis);
        return result.toString();
    }

    private List<String> splitFrames(String text, int width) {
        List<String> frames = new ArrayList<>();
        StringBuilder frame = new StringBuilder();
        for (int offset = 0; offset < text.length();) {
            int cp = text.codePointAt(offset);
            String next = new String(Character.toChars(cp));
            String candidate = frame + next;
            if (!frame.isEmpty() && !fits(metrics.measure(candidate, false), width)) {
                frames.add(frame.toString());
                frame.setLength(0);
            }
            if (fits(metrics.measure(frame + next, false), width)) frame.append(next);
            offset += Character.charCount(cp);
        }
        if (!frame.isEmpty()) frames.add(frame.toString());
        return frames;
    }
}