package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.logout.api.LogoutServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyLogoutServer implements LogoutServer {

    @Override
    public List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }
}
