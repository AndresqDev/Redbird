package me.qiooip.lazarus.modules.messaging.support;

import me.qiooip.lazarus.modules.messaging.api.MessagingServer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FakeMessagingServer implements MessagingServer {

    public final Map<String, Player> playersByName = new HashMap<>();
    public final Map<UUID, Player> playersByUuid = new HashMap<>();

    @Override
    public Player getPlayer(String name) {
        return this.playersByName.get(name);
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return this.playersByUuid.get(uuid);
    }
}
