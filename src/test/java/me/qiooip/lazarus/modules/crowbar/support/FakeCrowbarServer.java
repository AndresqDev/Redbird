package me.qiooip.lazarus.modules.crowbar.support;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarServer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class FakeCrowbarServer implements CrowbarServer {

    public final Map<String, Player> players = new HashMap<>();

    @Override
    public Player getPlayer(String name) {
        return this.players.get(name);
    }
}
