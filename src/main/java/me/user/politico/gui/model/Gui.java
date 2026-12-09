package me.user.politico.gui.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.kyori.adventure.text.Component;

/** Immutable definition of an inventory GUI. Create it with {@link GuiBuilder}. */
public final class Gui {
    private final Component title;
    private final int size;
    private final Map<Integer, GuiElement> elements;
    private final Runnable onClose;
    private final boolean locked;

    Gui(Component title, int size, Map<Integer, GuiElement> elements, Runnable onClose, boolean locked) {
        this.title = title;
        this.size = size;
        this.elements = Collections.unmodifiableMap(new LinkedHashMap<>(elements));
        this.onClose = onClose;
        this.locked = locked;
    }

    public Component title() { return title; }
    public int size() { return size; }
    public Map<Integer, GuiElement> elements() { return elements; }
    public Runnable onClose() { return onClose; }
    public boolean locked() { return locked; }
}
