package me.user.politico.actionbar.model;

/** Supplies metrics and spacer glyphs for the resource pack/font Politico targets. */
public interface FontMetricsProvider {
    GlyphMetrics glyphMetrics(int codePoint, boolean bold);

    /**
     * Returns text whose cursor advance is the requested non-negative pixel count, or an empty
     * string if the configured spacer glyphs cannot represent it exactly.
     */
    String spacer(int pixels);

    default TextMetrics measure(String text, boolean bold) {
        int cursor = 0;
        int min = 0;
        int max = 0;
        for (int offset = 0; offset < text.length();) {
            int codePoint = text.codePointAt(offset);
            GlyphMetrics glyph = glyphMetrics(codePoint, bold);
            min = Math.min(min, cursor + glyph.minX());
            max = Math.max(max, cursor + glyph.maxX());
            cursor += glyph.advance();
            min = Math.min(min, cursor);
            max = Math.max(max, cursor);
            offset += Character.charCount(codePoint);
        }
        return new TextMetrics(cursor, min, max);
    }
}
