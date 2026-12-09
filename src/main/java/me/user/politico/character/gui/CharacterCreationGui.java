package me.user.politico.character.gui;

import java.util.*;
import java.util.logging.Level;

import me.user.politico.character.business.CharacterService;
import me.user.politico.configLoader.ConfigLoader;
import me.user.politico.gui.GuiManager;
import me.user.politico.gui.model.Gui;
import me.user.politico.gui.model.GuiBuilder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

/** Backstory selection menu; character rules remain in CharacterService. */
public final class CharacterCreationGui {
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final GuiManager guiManager;
    private final CharacterService service;
    private final ConfigLoader configLoader;
    private final JavaPlugin plugin;

    record Backstory (String name, List<String> lore) {}
    record GuiItemStack (int slot, ItemStack item) {}

    public CharacterCreationGui(GuiManager guiManager, CharacterService service, ConfigLoader configLoader, JavaPlugin plugin) {
        this.guiManager=guiManager;
        this.service=service;
        this.configLoader=configLoader;
        this.plugin=plugin;
    }

    static class CharacterCreationSession {

        private String firstName;
        private String surname;
        private int selectedBackstory;
        private int backstoryIndex;

        public CharacterCreationSession() {
            this.firstName = null;
            this.surname = null;
            this.selectedBackstory = 0;
            this.backstoryIndex = 0;
        }


        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getSurname() {
            return surname;
        }

        public void setSurname(String surname) {
            this.surname = surname;
        }

        public int getSelectedBackstory() {
            return selectedBackstory;
        }

        public void setSelectedBackstory(int selectedBackstory) {
            this.selectedBackstory = selectedBackstory;
        }

        public int getBackstoryIndex() {
            return backstoryIndex;
        }

        public void setBackstoryIndex(int backstoryIndex) {
            this.backstoryIndex = backstoryIndex;
        }
    }

    public void open(Player player) {
        open(player, new CharacterCreationSession());
    }

    public void open(Player player, CharacterCreationSession session) {
        // Checking active character to deny player if they have.
        service.activeCharacter(player.getUniqueId())
                .whenComplete((activeCharacter, error) ->

            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) {
                    return;
                }

                if (error != null) {
                    plugin.getLogger().log(
                            Level.SEVERE,
                            "Could not check active character",
                            error
                    );

                    player.sendMessage(
                            MINI.deserialize(
                                    "<red>Could not load your character data.</red>"
                            )
                    );

                    return;
                }

                if (activeCharacter.isPresent()) {
                    player.sendMessage(
                            MINI.deserialize(
                                    "<red>You already have a living character"
                            )
                    );
                    return;
                }

                buildGui(player, session);
            }));
    }

    private void buildGui(Player player, CharacterCreationSession session) {

        // Loading configs.

        FileConfiguration config = configLoader.getConfig("character");

        int size = config.getInt("characterGui.size");

        GuiItemStack acceptItem = loadItem("characterGui.guiItems.acceptItem", config);
        GuiItemStack acceptItemDeny = loadItem("characterGui.guiItems.acceptItemDeny", config);
        GuiItemStack firstnameItem = loadItem("characterGui.guiItems.firstnameItem", config, session.getFirstName());
        GuiItemStack surnameItem = loadItem("characterGui.guiItems.surnameItem", config, session.getSurname());
        GuiItemStack next = loadItem("characterGui.guiItems.next", config);
        GuiItemStack prev = loadItem("characterGui.guiItems.prev", config);

        List<Backstory> backstoryList = loadBackstory(config);

        List<ItemStack> backstoryItems = convertBackstory(config, backstoryList, session.getSelectedBackstory());

        GuiBuilder builder=new GuiBuilder("Create your character",size);

        // Actions for rules.
        if (!service.isValidCreationSession(
                session.getFirstName(),
                session.getSurname(),
                session.getSelectedBackstory(),
                backstoryItems.size()
        )) {
            builder.item(acceptItemDeny.slot, acceptItemDeny.item, context -> context
                    .player()
                    .sendMessage(MINI.deserialize("There are problems with your character. \nPlease enter both names and select a backstory")));
        } else {
            builder.item(acceptItem.slot, acceptItem.item, context -> {
                service.create(
                        context.player().getUniqueId(),
                        session.getFirstName() + " " + session.getSurname(),
                        backstoryList.get(session.getSelectedBackstory()).name
                ).whenComplete((integer, error) -> {
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        if (!context.player().isOnline()) {
                            return;
                        }

                        if (error != null) {
                            plugin.getLogger().log(
                                    Level.SEVERE,
                                    "Could not create character",
                                    error
                            );

                            context.player().sendMessage(MINI.deserialize("Could not create your character."));
                            return;
                        }
                        context.player().sendMessage(MINI.deserialize("Character created."));
                        guiManager.close(player);
                    });
                });
            });
        }

        builder.item(firstnameItem.slot, firstnameItem.item, context -> {

            guiManager.signInput()
                    .requestInput(context.player(), "")
                    .thenAccept(result -> {
                        if (result.cancelled()) {
                            return;
                        }

                        String firstnameUnAltered = result.text();

                        String firstname = firstnameUnAltered.toLowerCase().substring(0, 1).toUpperCase() + firstnameUnAltered.toLowerCase().substring(1);

                        Bukkit.getScheduler().runTask(plugin, () -> {
                            if (!player.isOnline()) {
                                return;
                            }

                            session.setFirstName(firstname);
                            buildGui(player, session);
                        });
                    });
        }).item(surnameItem.slot, surnameItem.item, context -> {
            guiManager.signInput()
                    .requestInput(context.player(), "")
                    .thenAccept(result -> {
                        if (result.cancelled()) {
                            return;
                        }

                        String surnameUnAltered = result.text();

                        String surname = surnameUnAltered.substring(0, 1).toUpperCase() + result.text().substring(1);

                        Bukkit.getScheduler().runTask(plugin, () -> {
                            if (!player.isOnline()) {
                                return;
                            }

                            session.setSurname(surname);
                            buildGui(player, session);
                        });
                    });
        }).item(prev.slot,prev.item, context -> {
            if (session.getBackstoryIndex() == 0) return;
            session.setBackstoryIndex(session.getBackstoryIndex() - 1);
            buildGui(player, session);
        }).item(next.slot, next.item, context -> {
            session.setBackstoryIndex(session.getBackstoryIndex() + 1);
            buildGui(player, session);
        }).lock(true);

        turnPageBackstories(builder, backstoryItems, session);

        Gui gui = builder.build();

        guiManager.open(player, gui);
    }

    private GuiBuilder turnPageBackstories(GuiBuilder builder, List<ItemStack> backstories, CharacterCreationSession session) {
        int backStorySize = backstories.size();

        if (backStorySize == 0) {
            return builder;
        }

        int pageSize = 7;
        int pagePosition = 19;
        int listIndex = session.getBackstoryIndex();

        for (int i = 0; i < pageSize; i++) {
            if (listIndex == backStorySize) {
                listIndex = 0;
            }

            int selectedIndex = listIndex % backStorySize;

            builder.item(
                    pagePosition,
                    backstories.get(selectedIndex),
                    context -> {
                        session.setSelectedBackstory(selectedIndex);
                        buildGui(context.player(), session);
                    });
            pagePosition++;
            listIndex++;
        }

        return builder;
    }

    private GuiItemStack loadItem(String path, ConfigurationSection config) {
        return loadItem(path, config, null);
    }

    private GuiItemStack loadItem(String path, ConfigurationSection config, String altTitle) {
        ConfigurationSection itemConfig = config.getConfigurationSection(path);

        if (itemConfig == null) {
            throw new IllegalArgumentException(
                    "Missing or invalid config section at path: " + path
            );
        }

        String titleString = itemConfig.getString("title");
        List<String> loreValue = itemConfig.getStringList("lore");
        String materialString = itemConfig.getString("material");
        int slotValue = itemConfig.getInt("slot");

        if (titleString == null || materialString == null) {
            throw new IllegalArgumentException("Missing or invalid config section at path: " + path);
        }

        List<Component> loreList = new ArrayList<>();

        for (String loreString:loreValue) {

            Component lore = MINI.deserialize(loreString);

            loreList.add(lore);
        }

        Component title = altTitle == null ? MINI.deserialize(titleString) : Component.text(altTitle);

        ItemStack item = new ItemStack(Objects.requireNonNull(Material.getMaterial(materialString)));
        ItemMeta meta = item.getItemMeta();
        meta.lore(loreList);
        meta.customName(title);
        item.setItemMeta(meta);

        return new GuiItemStack(slotValue, item);
    }

    private List<ItemStack> convertBackstory(ConfigurationSection config, List<Backstory> backstoryList, int selectedBackstory) {
        // Load config
        String selectMaterial = config.getString("characterGui.guiItems.backstoryItem.selected");
        String unselectMaterial = config.getString("characterGui.guiItems.backstoryItem.unselected");

        // Check errors

        if (selectMaterial == null || selectMaterial.isEmpty()) {
            throw new RuntimeException("Invalid backstory material at characterGui.guiItems.backstoryItem.selected");
        }

        if (unselectMaterial == null || unselectMaterial.isEmpty()) {
            throw new RuntimeException("Invalid backstory material at characterGui.guiItems.backstoryItem.unselected");
        }

        // Ready reading backstories
        int listIndex = 0;
        List<ItemStack> backstoryItems = new ArrayList<>();

        for (Backstory backstory : backstoryList) {

            List<Component> lore = new ArrayList<>();

            for (String loreString : backstory.lore) {
                lore.add(MINI.deserialize(loreString));
            }

            // Ready title and material

            Material material;
            String title;

            if (listIndex == selectedBackstory) {
                material = Material.getMaterial(selectMaterial);
                title = "<bold>" + backstory.name.toUpperCase() + "</bold>";
            } else {
                material = Material.getMaterial(unselectMaterial);
                title = backstory.name;
            }

            listIndex++;

            if (material == null) {
                throw new IllegalArgumentException("Invalid backstory item at characterGui.guiItems.backstoryItem");
            }

            // Create backstory item.
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();
            meta.lore(lore);
            meta.customName(MINI.deserialize(title));
            item.setItemMeta(meta);

            backstoryItems.add(item);
        }

        return backstoryItems;
    }

    private List<Backstory> loadBackstory(ConfigurationSection config) {
        List<?> rawBackstories = config.getList("characterGui.guiItems.backstories");

        if (rawBackstories == null) {
            return List.of();
        }

        List<Backstory> backstories = new ArrayList<>();

        for (Object rawBackstory : rawBackstories) {
            if (!(rawBackstory instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException("Each backstory must be a YAML section/map.");
            }
            Object nameValue = map.get("name");
            Object loreValue = map.get("lore");

            if (!(nameValue instanceof String name)) {
                throw new IllegalArgumentException("Invalid backstory item at characterGui.guiItems.backstoryItem");
            }
            List<String> lore = new ArrayList<>();
            if (loreValue instanceof List<?> rawLore) {
                for (Object line : rawLore) {
                    if (!(line instanceof String text)) {
                        throw new IllegalArgumentException("Lore for backstory '" + name + "' must be a string.");
                    }
                    lore.add(text);
                }
            }
            backstories.add(new Backstory(name, lore));
        }

        return backstories;
    }
}
