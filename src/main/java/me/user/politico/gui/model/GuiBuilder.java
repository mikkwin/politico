package me.user.politico.gui.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;

/** Fluent builder that subsystem menus can use without implementing inventory listeners. */
public final class GuiBuilder {
    private final Component title;
    private final int size;
    private final Map<Integer, GuiElement> elements = new LinkedHashMap<>();
    private Runnable onClose;
    private boolean lock;

    public GuiBuilder(String title, int size) {
        this(Component.text(Objects.requireNonNull(title, "title")), size);
        this.lock = false;
    }

    public GuiBuilder(Component title, int size) {
        this.title = Objects.requireNonNull(title, "title");
        if (size < 9 || size > 54 || size % 9 != 0) {
            throw new IllegalArgumentException("GUI size must be a multiple of 9 between 9 and 54");
        }
        this.size = size;
        this.lock = false;
    }

    public GuiBuilder item(int slot, ItemStack item) { return item(slot, item, null); }

    public GuiBuilder item(int slot, ItemStack item, Consumer<GuiClickContext> action) {
        if (slot < 0 || slot >= size) throw new IllegalArgumentException("Slot " + slot + " is outside GUI size " + size);
        if (elements.containsKey(slot)) throw new IllegalArgumentException("Slot " + slot + " is already assigned");
        elements.put(slot, new GuiElement(item, action));
        return this;
    }

    /** Locks the GUI so the player cannot close it. */
    public GuiBuilder lock(boolean lock) {
        this.lock = lock;
        return this;
    }

    public GuiBuilder onClose(Runnable action) { this.onClose = action; return this; }

    public Gui build() { return new Gui(title, size, elements, onClose, lock); }
}
