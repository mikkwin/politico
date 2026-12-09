package me.user.politico.playerHealth.actionbar;

import me.user.politico.actionbar.model.HudComponentBuilder;
import me.user.politico.actionbar.model.HudPosition;
import me.user.politico.actionbar.model.HudComponent;
import me.user.politico.actionbar.model.OverflowPolicy;
import me.user.politico.playerHealth.business.HealthService;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.entity.Player;

public class HealthHudComponent {

    private final HealthService healthService;

    public HealthHudComponent(HealthService healthService) {
        this.healthService = healthService;
    }

    public HudComponent build() {
        return new HudComponentBuilder("health", HudPosition.LEFT)
                .priority(100)
                .overflow(OverflowPolicy.TRUNCATE)
                .renderer(this::render)
                .build();
    }

    private Component render(Player player) {
        return healthService.currentHealth(player.getUniqueId())
                .map(health -> Component.text()
                        .append(Component.text("♥ ", NamedTextColor.RED))
                        .append(Component.text(
                                String.format("%.0f", health.health()),
                                NamedTextColor.WHITE
                        ))
                        .build()
                )
                .orElse(Component.empty());
    }
}