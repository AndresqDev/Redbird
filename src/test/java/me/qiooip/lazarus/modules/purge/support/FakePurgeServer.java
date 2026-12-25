package me.qiooip.lazarus.modules.purge.support;

import me.qiooip.lazarus.modules.purge.api.PurgeServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakePurgeServer implements PurgeServer {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
