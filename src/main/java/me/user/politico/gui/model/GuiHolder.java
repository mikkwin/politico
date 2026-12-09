package me.user.politico.gui.model;

import java.util.UUID;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Marks inventories as Politico GUIs; titles are never used to identify a GUI. */
public final class GuiHolder implements InventoryHolder {
    private final UUID sessionId = UUID.randomUUID();
    private final Gui gui;
    private Inventory inventory;

    public GuiHolder(Gui gui) { this.gui = gui; }
    public UUID sessionId() { return sessionId; }
    public Gui gui() { return gui; }
    public void inventory(Inventory inventory) { this.inventory = inventory; }
    @Override public Inventory getInventory() { return inventory; }
}
