package me.qiooip.lazarus.modules.logout.support;

import me.qiooip.lazarus.modules.logout.api.LogoutServer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeLogoutServer implements LogoutServer {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
