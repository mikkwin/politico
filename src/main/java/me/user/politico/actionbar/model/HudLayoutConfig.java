package me.user.politico.actionbar.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Immutable region configuration. Coordinates are logical font pixels, not screen pixels. */
public final class HudLayoutConfig {
    private final Map<HudPosition, HudRegion> regions;
    private final int totalWidth;

    public HudLayoutConfig(Map<HudPosition, HudRegion> regions, int totalWidth) {
        if (totalWidth <= 0) throw new IllegalArgumentException("totalWidth must be positive");
        Objects.requireNonNull(regions, "regions");
        EnumMap<HudPosition, HudRegion> copy = new EnumMap<>(HudPosition.class);
        copy.putAll(regions);
        for (HudPosition position : HudPosition.values()) {
            HudRegion region = copy.get(position);
            if (region == null) throw new IllegalArgumentException("Missing region: " + position);
            if (region.endX() > totalWidth) throw new IllegalArgumentException("Region exceeds total width: " + position);
        }
        for (HudPosition a : HudPosition.values()) {
            for (HudPosition b : HudPosition.values()) {
                if (a.ordinal() >= b.ordinal()) continue;
                HudRegion first = copy.get(a);
                HudRegion second = copy.get(b);
                if (first.startX() < second.endX() && second.startX() < first.endX()) {
                    throw new IllegalArgumentException("HUD regions overlap: " + a + " and " + b);
                }
            }
        }
        this.regions = Map.copyOf(copy);
        this.totalWidth = totalWidth;
    }

    /** Conservative example layout. Tune these boundaries against the target resource pack/client. */
    public static HudLayoutConfig defaults() {
        return new HudLayoutConfig(Map.of(
                HudPosition.LEFT, new HudRegion(0, 50),
                HudPosition.CENTER, new HudRegion(60, 120),
                HudPosition.RIGHT, new HudRegion(130, 180)
        ), 180);
    }

    public HudRegion region(HudPosition position) { return regions.get(position); }
    public Map<HudPosition, HudRegion> regions() { return regions; }
    public int totalWidth() { return totalWidth; }
}
