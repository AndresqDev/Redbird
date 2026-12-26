package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FakeTimersPlayers implements TimersPlayers {

    public final Map<UUID, Player> online = new HashMap<>();

    @Override
    public Player getPlayer(UUID uuid) {
        return this.online.get(uuid);
    }
}
