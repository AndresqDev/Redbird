package me.qiooip.lazarus.modules.dragon.support;

import me.qiooip.lazarus.modules.dragon.api.DragonPlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeDragonPlayers implements DragonPlayers {

    public final Map<String, Player> players = new HashMap<>();
    public final List<String> requested = new ArrayList<>();

    @Override
    public Player findPlayer(String name) {
        this.requested.add(name);
        return this.players.get(name);
    }
}
