package me.qiooip.lazarus.modules.goldenapple.support;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeGoldenAppleServer implements GoldenAppleServer {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
