
package me.user.politico.dependency;

import me.user.politico.actionbar.ActionBarManager;
import me.user.politico.character.CharacterManager;
import me.user.politico.configLoader.ConfigLoader;
import me.user.politico.event.EventDispatcher;
import me.user.politico.gui.GuiManager;
import me.user.politico.localChat.LocalChatManager;
import me.user.politico.player.PlayerManager;
import me.user.politico.playerHealth.PlayerHealthManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginContainer {

    private final PlayerManager playerManager;
    private final GuiManager guiManager;
    private final CharacterManager characterManager;
    private final ActionBarManager actionBarManager;
    private final EventDispatcher eventDispatcher;
    private final PlayerHealthManager playerHealthManager;
    private final LocalChatManager localChatManager;

    public PluginContainer(JavaPlugin plugin, ConfigLoader configLoader) {
        this.eventDispatcher = new EventDispatcher(plugin.getLogger());
        this.guiManager = new GuiManager(plugin);
        this.characterManager = new CharacterManager(plugin, configLoader, guiManager, eventDispatcher);
        this.playerManager = new PlayerManager(plugin, characterManager, eventDispatcher, configLoader);
        this.actionBarManager = new ActionBarManager(plugin, configLoader, eventDispatcher);
        this.playerHealthManager = new PlayerHealthManager(plugin, configLoader.getConfig("damage"), actionBarManager, eventDispatcher);
        this.localChatManager = new LocalChatManager(plugin, configLoader, characterManager);
    }

    public ActionBarManager actionBarManager() {
        return actionBarManager;
    }

    public GuiManager guiManager() {
        return guiManager;
    }

    public PlayerManager playerManager() {
        return playerManager;
    }

    public CharacterManager characterManager() {
        return characterManager;
    }

    public PlayerHealthManager playerHealthManager() {
        return playerHealthManager;
    }

    public LocalChatManager localChatManager() {
        return localChatManager;
    }

    public EventDispatcher eventDispatcher() {
        return eventDispatcher;
    }
}
