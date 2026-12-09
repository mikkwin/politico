package me.user.politico.actionbar.model;

/** Glyph bounds relative to the text cursor before the glyph is drawn. */
public record GlyphMetrics(int advance, int minX, int maxX) {
    public GlyphMetrics {
        if (maxX < minX) throw new IllegalArgumentException("maxX must be >= minX");
    }
}
