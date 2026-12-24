package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.economy.api.Cancellable;
import me.qiooip.lazarus.modules.economy.api.SignShopScheduler;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

public final class LegacySignShopScheduler implements SignShopScheduler {

    @Override
    public Cancellable schedule(Runnable runnable, long delayTicks) {
        BukkitTask task = Bukkit.getScheduler().runTaskLaterAsynchronously(Lazarus.getInstance(), runnable, delayTicks);
        return task::cancel;
    }
}
