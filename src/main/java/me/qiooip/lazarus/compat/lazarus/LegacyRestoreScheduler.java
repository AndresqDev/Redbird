package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.restore.api.RestoreScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class LegacyRestoreScheduler implements RestoreScheduler {

    private final Plugin plugin;

    public LegacyRestoreScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void runSync(Runnable task) {
        Bukkit.getScheduler().runTask(this.plugin, task);
    }
}
