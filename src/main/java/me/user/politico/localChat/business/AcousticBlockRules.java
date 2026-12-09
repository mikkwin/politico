package me.user.politico.localChat.business;

import me.user.politico.localChat.model.AcousticPosition;
import me.user.politico.localChat.model.LocalChatSettings;
import org.bukkit.Material;
import org.bukkit.World;

/** Bukkit-backed acoustic block lookup. Never loads chunks to answer a chat query. */
public final class AcousticBlockRules {
    private final World world;
    private final LocalChatSettings settings;

    public AcousticBlockRules(World world, LocalChatSettings settings) {
        this.world = world;
        this.settings = settings;
    }

    public boolean isTraversable(AcousticPosition position) {
        if (position.y() < world.getMinHeight() || position.y() >= world.getMaxHeight()) {
            return false;
        }

        int chunkX = position.x() >> 4;
        int chunkZ = position.z() >> 4;
        if (!world.isChunkLoaded(chunkX, chunkZ)) {
            return false;
        }

        Material material = world.getBlockAt(position.x(), position.y(), position.z()).getType();
        return settings.allows(material);
    }
}
