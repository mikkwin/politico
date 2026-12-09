package me.user.politico.actionbar.model;

/** Pixel boundaries for a logical HUD region. The end coordinate is exclusive. */
public record HudRegion(int startX, int endX) {
    public HudRegion {
        if (startX < 0 || endX <= startX) {
            throw new IllegalArgumentException("HUD region must have non-negative, increasing boundaries");
        }
    }

    public int width() {
        return endX - startX;
    }
}
