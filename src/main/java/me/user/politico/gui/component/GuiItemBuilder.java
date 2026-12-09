package me.user.politico.gui.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Small reusable item builder for GUI icons and descriptions. */
public final class GuiItemBuilder {
    private final ItemStack item;
    private Component name;
    private final List<Component> lore = new ArrayList<>();

    public GuiItemBuilder(Material material) {
        this.item = new ItemStack(Objects.requireNonNull(material, "material"));
    }

    public GuiItemBuilder name(String name) { this.name = Component.text(name); return this; }
    public GuiItemBuilder lore(String line) { this.lore.add(Component.text(line)); return this; }
    public GuiItemBuilder lore(List<String> lines) { lines.forEach(this::lore); return this; }

    public ItemStack build() {
        ItemStack result = item.clone();
        ItemMeta meta = result.getItemMeta();
        if (name != null) meta.displayName(name);
        if (!lore.isEmpty()) meta.lore(List.copyOf(lore));
        result.setItemMeta(meta);
        return result;
    }
}
