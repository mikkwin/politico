package me.user.politico.subSystemInterface;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public interface LocalChatManagerInterface {
    boolean isEnabled();

    void handleMessage(UUID senderUuid, Component message);

    void handleMessage(@NotNull UUID uniqueId, Component message, boolean b);
}
