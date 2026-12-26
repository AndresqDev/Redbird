package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarPlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeLunarPlayers implements LunarPlayers {

    public final Map<UUID, Player> byUuid = new HashMap<>();
    public List<Player> online = new ArrayList<>();
    public final List<UUID> playerLookups = new ArrayList<>();

    @Override
    public Player getPlayer(UUID uuid) {
        this.playerLookups.add(uuid);
        return this.byUuid.get(uuid);
    }

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return this.online;
    }
}
