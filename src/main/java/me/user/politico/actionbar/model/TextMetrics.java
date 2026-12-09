package me.user.politico.actionbar.model;

/** Measured text cursor advance and aggregate visual bounds. */
public record TextMetrics(int advance, int minX, int maxX) {
    public int visualWidth() { return maxX - minX; }
}
