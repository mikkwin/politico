package me.user.politico.gui.model;

import java.util.Objects;
import java.util.function.Consumer;
import org.bukkit.inventory.ItemStack;

/** A displayed item and the optional action associated with it. */
public final class GuiElement {
    private final ItemStack item;
    private final Consumer<GuiClickContext> action;

    public GuiElement(ItemStack item, Consumer<GuiClickContext> action) {
        this.item = Objects.requireNonNull(item, "item").clone();
        this.action = action;
    }

    public ItemStack item() { return item.clone(); }
    public Consumer<GuiClickContext> action() { return action; }
}
