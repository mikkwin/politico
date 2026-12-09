package me.user.politico.workshop.listener;

import me.user.politico.workshop.service.WorkshopService;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class PlayerListener implements Listener {
    WorkshopService workshopService;

    public PlayerListener(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    public void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();

        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.LEFT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();

        if (block == null || block.getType() != Material.LECTERN) {
            return;
        }

        workshopService.handleInteraction(event.getPlayer(), block);
    }
}
