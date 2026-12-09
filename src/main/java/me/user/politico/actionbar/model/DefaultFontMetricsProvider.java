package me.user.politico.actionbar.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configurable metrics registry. Unknown glyphs use a conservative fallback; exact HUD alignment
 * requires registering metrics that match the resource pack actually shipped to players.
 */
public final class DefaultFontMetricsProvider implements FontMetricsProvider {
    private final Map<Integer, GlyphMetrics> glyphs = new ConcurrentHashMap<>();
    private final Map<Integer, String> spacers = new ConcurrentHashMap<>();

    public DefaultFontMetricsProvider() {
        // Approximate vanilla-like ASCII widths. Replace/register exact values for the chosen pack.
        for (int cp = 32; cp <= 126; cp++) glyphs.put(cp, new GlyphMetrics(defaultWidth(cp), 0, defaultWidth(cp)));
        glyphs.put((int) ' ', new GlyphMetrics(4, 0, 4));
        // Vanilla space is safe without a resource pack; register 1-3px custom spacers when
        // the shipped resource pack defines matching space-provider glyphs.
        spacers.put(4, " ");
    }

    private static int defaultWidth(int cp) {
        return switch (cp) {
            case 'i', 'l', '!', '.', ',', ':', ';', '|', '\'', '`' -> 2;
            case 'f', 't', 'I', '[', ']', '(', ')', '{', '}', ' ' -> 4;
            case 'm', 'w', 'M', 'W', '@', '~' -> 7;
            default -> 6;
        };
    }

    public void registerGlyph(int codePoint, GlyphMetrics metrics) {
        if (!Character.isValidCodePoint(codePoint)) throw new IllegalArgumentException("Invalid code point");
        glyphs.put(codePoint, metrics);
    }

    /** Registers a resource-pack glyph/string whose measured advance equals {@code pixels}. */
    public void registerSpacer(int pixels, String glyph) {
        if (pixels <= 0) throw new IllegalArgumentException("pixels must be positive");
        spacers.put(pixels, glyph);
        if (glyph.codePointCount(0, glyph.length()) == 1) {
            glyphs.put(glyph.codePointAt(0), new GlyphMetrics(pixels, 0, 0));
        }
    }

    @Override
    public GlyphMetrics glyphMetrics(int codePoint, boolean bold) {
        GlyphMetrics metrics = glyphs.getOrDefault(codePoint, new GlyphMetrics(6, 0, 6));
        if (!bold || metrics.advance() <= 0) return metrics;
        // Vanilla bold text typically advances one extra pixel; custom glyphs can register exact metrics.
        return new GlyphMetrics(metrics.advance() + 1, metrics.minX(), metrics.maxX() + 1);
    }

    @Override
    public String spacer(int pixels) {
        if (pixels < 0) return "";
        StringBuilder result = new StringBuilder();
        int remaining = pixels;
        while (remaining > 0) {
            int best = 0;
            for (Integer width : spacers.keySet()) if (width <= remaining && width > best) best = width;
            if (best == 0) break;
            result.append(spacers.get(best));
            remaining -= best;
        }
        return result.toString();
    }
}
