package me.user.politico.playerHealth.listener;

import me.user.politico.character.CharacterManager;
import me.user.politico.playerHealth.business.HealthService;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class HitListener implements Listener {
    private HealthService healthService;

    public HitListener(HealthService healthService) {
        this.healthService = healthService;
    }


    @EventHandler
    public void onPlayerHit(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        EntityDamageEvent.DamageCause cause = event.getCause();
        double damage = event.getDamage();

        if (!(entity instanceof Player player)) {
            return;
        }

        event.setCancelled(true);

        healthService.applyHealthChange(player, event);
    }
}
