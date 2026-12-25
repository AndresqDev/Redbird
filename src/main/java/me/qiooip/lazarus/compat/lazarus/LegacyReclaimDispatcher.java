package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimDispatcher;
import org.bukkit.Bukkit;

public final class LegacyReclaimDispatcher implements ReclaimDispatcher {

    @Override
    public void dispatchConsoleCommand(String command) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }
}
