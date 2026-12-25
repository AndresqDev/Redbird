package me.qiooip.lazarus.modules.rankrevive.support;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeRankReviveServer implements RankReviveServer {

    public final List<Player> onlinePlayers = new ArrayList<>();
    public final Map<String, OfflinePlayer> offlinePlayers = new HashMap<>();
    public final List<Runnable> asyncTasks = new ArrayList<>();
    public final List<String> lookups = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }

    @Override
    public OfflinePlayer findOfflinePlayer(String name) {
        this.lookups.add(name);
        return this.offlinePlayers.get(name);
    }

    @Override
    public void runAsync(Runnable runnable) {
        this.asyncTasks.add(runnable);
    }

    public void runPending() {
        List<Runnable> tasks = new ArrayList<>(this.asyncTasks);
        this.asyncTasks.clear();
        for(Runnable task : tasks) {
            task.run();
        }
    }
}
