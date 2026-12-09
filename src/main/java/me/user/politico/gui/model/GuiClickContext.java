package me.user.politico.gui.model;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/** Information supplied to a GUI action. Business permissions must still be checked by the owning subsystem. */
public record GuiClickContext(Player player, Gui gui, int slot, ClickType clickType, ItemStack clickedItem) { }
