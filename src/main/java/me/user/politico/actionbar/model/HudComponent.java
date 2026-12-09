package me.user.politico.actionbar.model;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/** One independently owned item of HUD content. Implementations should be cheap and non-blocking. */
public interface HudComponent {
    String id();
    HudPosition position();
    Component render(Player player);

    default int priority() { return 0; }
    default OverflowPolicy overflowPolicy() { return OverflowPolicy.TRUNCATE; }
    /** Optional text shown when the component is truncated and it fits in the remaining width. */
    default String ellipsis() { return "…"; }
}
