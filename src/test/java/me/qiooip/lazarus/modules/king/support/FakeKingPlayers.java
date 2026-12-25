package me.qiooip.lazarus.modules.king.support;

import me.qiooip.lazarus.modules.king.api.KingPlayers;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class FakeKingPlayers implements KingPlayers {

    public final Map<String, Player> online = new HashMap<>();

    @Override
    public Player findOnline(String name) {
        return this.online.get(name);
    }
}
