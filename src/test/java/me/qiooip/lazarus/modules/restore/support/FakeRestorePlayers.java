package me.qiooip.lazarus.modules.restore.support;

import me.qiooip.lazarus.modules.restore.api.RestorePlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeRestorePlayers implements RestorePlayers {

    public final Map<String, Player> online = new HashMap<>();
    public final List<String> requested = new ArrayList<>();

    @Override
    public Player findOnline(String name) {
        this.requested.add(name);
        return this.online.get(name);
    }
}
