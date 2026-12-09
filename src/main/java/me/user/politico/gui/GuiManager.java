package me.user.politico.gui;

import java.util.Objects;
import me.user.politico.gui.listener.GuiListener;
import me.user.politico.gui.input.SignInputManager;
import me.user.politico.gui.model.Gui;
import me.user.politico.gui.model.GuiElement;
import me.user.politico.gui.model.GuiHolder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

/** Public entry point for opening and managing GUIs across Politico subsystems. */
public final class GuiManager {
    private final JavaPlugin plugin;
    private final SignInputManager signInputManager;

    public GuiManager(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Bukkit.getPluginManager().registerEvents(new GuiListener(this, plugin), plugin);
        this.signInputManager = new SignInputManager(plugin);
    }

    public SignInputManager signInput() {
        return signInputManager;
    }

    public void open(Player player, Gui gui) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(gui, "gui");
        runAction(() -> {
            GuiHolder holder = new GuiHolder(gui);
            Inventory inventory = Bukkit.createInventory(holder, gui.size(), gui.title());
            holder.inventory(inventory);
            for (var entry : gui.elements().entrySet()) {
                GuiElement element = entry.getValue();
                inventory.setItem(entry.getKey(), element.item());
            }
            player.openInventory(inventory);
        });
    }

    public void close(Player player) {
        Objects.requireNonNull(player, "player");
        runAction(player::closeInventory);
    }

    /** Ensures Bukkit inventory operations and GUI actions run on the server thread. */
    public void runAction(Runnable action) {
        if (Bukkit.isPrimaryThread()) action.run();
        else Bukkit.getScheduler().runTask(plugin, action);
    }
}
