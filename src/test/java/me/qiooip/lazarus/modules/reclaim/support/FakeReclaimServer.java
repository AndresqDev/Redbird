package me.qiooip.lazarus.modules.reclaim.support;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeReclaimServer implements ReclaimServer {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
