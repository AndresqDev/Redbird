package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveServer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public final class LegacyRankReviveServer implements RankReviveServer {

    private final Plugin plugin;

    public LegacyRankReviveServer(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }

    @Override
    public OfflinePlayer findOfflinePlayer(String name) {
        return Bukkit.getOfflinePlayer(name);
    }

    @Override
    public void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, runnable);
    }
}
