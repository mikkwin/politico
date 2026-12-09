package me.user.politico.actionbar.model;

/** Behaviour used when a HUD component is wider than its assigned region. */
public enum OverflowPolicy {
    /** Show as much as fits, without cycling. */
    TRUNCATE,
    /** Cycle through consecutive fitting portions over successive renders. */
    CYCLE,
    /** Do not display the component when it does not fit. */
    HIDE
}
