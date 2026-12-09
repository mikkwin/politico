package me.user.politico.localChat.listener;

import me.user.politico.localChat.LocalChatManager;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/** Intercepts Paper chat and routes it through the local acoustic channel. */
public final class LocalChatListener implements Listener {
    private final LocalChatManager manager;

    public LocalChatListener(LocalChatManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        if (!manager.isEnabled()) {
            return;
        }

        String plainText = PlainTextComponentSerializer.plainText()
                .serialize(event.message());

        if (plainText.isEmpty()) {
            return;
        }

        event.setCancelled(true);

        if (plainText.charAt(0) == '!') {
            Component message = removeFirstCharacter(event.message());

            manager.handleMessage(
                    event.getPlayer().getUniqueId(),
                    message,
                    true
            );
            return;
        }

        manager.handleMessage(
                event.getPlayer().getUniqueId(),
                event.message()
        );
    }

    private Component removeFirstCharacter(Component component) {
        if (component instanceof TextComponent text) {
            return text.content(text.content().substring(1).toUpperCase());
        }

        return component;
    }
}
