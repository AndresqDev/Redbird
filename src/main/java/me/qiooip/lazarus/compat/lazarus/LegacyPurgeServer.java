package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.purge.api.PurgeServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyPurgeServer implements PurgeServer {

    @Override
    public List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }
}
