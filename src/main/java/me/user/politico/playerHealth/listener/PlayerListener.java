package me.user.politico.playerHealth.listener;

import me.user.politico.playerHealth.business.HealthService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {
    private final HealthService healthService;

    public PlayerListener(HealthService healthService) {
        this.healthService = healthService;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event){
        Player player = event.getPlayer();

        healthService.loadHealth(player.getUniqueId());
    }
}
