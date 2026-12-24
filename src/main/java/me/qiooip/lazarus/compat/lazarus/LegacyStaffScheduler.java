package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staff.api.StaffScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class LegacyStaffScheduler implements StaffScheduler {

    private final Plugin plugin;

    public LegacyStaffScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask(this.plugin, runnable);
    }
}
