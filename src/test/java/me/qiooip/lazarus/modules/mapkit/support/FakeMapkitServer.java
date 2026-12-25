package me.qiooip.lazarus.modules.mapkit.support;

import me.qiooip.lazarus.modules.mapkit.api.MapkitServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeMapkitServer implements MapkitServer {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
