package me.user.politico.gui.listener;

import me.user.politico.gui.GuiManager;
import me.user.politico.gui.model.GuiClickContext;
import me.user.politico.gui.model.GuiElement;
import me.user.politico.gui.model.GuiHolder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.event.KeyEvent;

public final class GuiListener implements Listener {
    private final GuiManager manager;
    private final JavaPlugin plugin;
    public GuiListener(GuiManager manager, JavaPlugin plugin) {
        this.manager = manager;
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof GuiHolder holder)) return;

        // Protect the GUI and prevent shift-clicking items from the player inventory into it.
        if (event.getClickedInventory() == top || event.isShiftClick() || event.getClick().isKeyboardClick()) {
            event.setCancelled(true);
        }
        if (event.getClickedInventory() != top || event.getRawSlot() < 0 || event.getRawSlot() >= top.getSize()) return;
        GuiElement element = holder.gui().elements().get(event.getRawSlot());
        if (element == null || element.action() == null || !(event.getWhoClicked() instanceof org.bukkit.entity.Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        int slot = event.getRawSlot();
        var clickType = event.getClick();
        ItemStack clickedCopy = clicked == null ? null : clicked.clone();
        manager.runAction(() -> element.action().accept(new GuiClickContext(player, holder.gui(), slot, clickType, clickedCopy)));
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof GuiHolder)) return;
        if (event.getRawSlots().stream().anyMatch(slot -> slot < event.getView().getTopInventory().getSize())) event.setCancelled(true);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof GuiHolder holder)) return;

        if (holder.gui().onClose() != null) manager.runAction(holder.gui().onClose());

        if (event.getReason() == InventoryCloseEvent.Reason.PLAYER
                && event.getPlayer() instanceof Player player
                && holder.gui().locked()
        ) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) {
                    manager.open(player, holder.gui());
                }
            });
        }
    }
}
