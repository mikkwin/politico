package me.user.politico.actionbar.model;

import java.util.Objects;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/** Fluent factory for common dynamic HUD components. */
public final class HudComponentBuilder {
    private final String id;
    private final HudPosition position;
    private Function<Player, Component> renderer;
    private int priority;
    private OverflowPolicy overflowPolicy = OverflowPolicy.TRUNCATE;
    private String ellipsis = "…";

    public HudComponentBuilder(String id, HudPosition position) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        this.id = id;
        this.position = Objects.requireNonNull(position, "position");
    }

    public HudComponentBuilder renderer(Function<Player, Component> renderer) {
        this.renderer = Objects.requireNonNull(renderer, "renderer");
        return this;
    }

    public HudComponentBuilder priority(int priority) { this.priority = priority; return this; }
    public HudComponentBuilder overflow(OverflowPolicy policy) {
        this.overflowPolicy = Objects.requireNonNull(policy, "policy");
        return this;
    }
    public HudComponentBuilder ellipsis(String ellipsis) {
        this.ellipsis = Objects.requireNonNull(ellipsis, "ellipsis");
        return this;
    }

    public HudComponent build() {
        if (renderer == null) throw new IllegalStateException("renderer must be configured");
        Function<Player, Component> renderFunction = renderer;
        int componentPriority = priority;
        OverflowPolicy policy = overflowPolicy;
        String componentEllipsis = ellipsis;
        return new HudComponent() {
            @Override public String id() { return id; }
            @Override public HudPosition position() { return position; }
            @Override public Component render(Player player) { return renderFunction.apply(player); }
            @Override public int priority() { return componentPriority; }
            @Override public OverflowPolicy overflowPolicy() { return policy; }
            @Override public String ellipsis() { return componentEllipsis; }
        };
    }
}
