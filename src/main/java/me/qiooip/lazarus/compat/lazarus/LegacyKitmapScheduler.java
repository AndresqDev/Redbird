package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.kitmap.api.KitmapScheduler;
import me.qiooip.lazarus.modules.kitmap.api.KitmapTaskHandle;
import me.qiooip.lazarus.utils.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyKitmapScheduler implements KitmapScheduler {

    private final Plugin plugin;

    public LegacyKitmapScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public KitmapTaskHandle runSyncTimer(long delayTicks, long periodTicks, Runnable action) {
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this.plugin, action,
            delayTicks, periodTicks);
        return task::cancel;
    }

    @Override
    public void runAsync(Runnable action) {
        Tasks.async(action::run);
    }
}
