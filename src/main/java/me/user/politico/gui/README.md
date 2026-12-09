# Politico GUI subsystem

Subsystem menus define their own `Gui` and business actions. The shared `GuiManager` owns opening/closing inventories, and one `GuiListener` handles clicks and drags for every Politico GUI. Inventory titles are not used to identify menus; a `GuiHolder` identifies each inventory session.

## Example: a menu owned by a subsystem

```java
Gui menu = new GuiBuilder("Create settlement", 27)
    .item(11, new GuiItemBuilder(Material.OAK_SIGN)
        .name("Choose a name")
        .lore("Enter the proposed settlement name")
        .build(), context -> {
            // Delegate to this subsystem's manager/service.
            // Validate permissions and input in the business layer, not here.
        })
    .item(15, new GuiItemBuilder(Material.BARRIER)
        .name("Cancel")
        .build(), context -> guiManager.close(context.player()))
    .build();

// Obtain the shared manager through the plugin container:
plugin.getContainer().guiManager().open(player, menu);
```

`GuiBuilder` validates inventory size, slot bounds, and duplicate slot assignments. `GuiItemBuilder` provides consistent names and lore. Menus can attach an `onClose` callback. Use action callbacks only to hand the intent to the owning subsystem; sensitive operations must re-check authorization in its business layer.
