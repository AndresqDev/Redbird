package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicServer;
import org.bukkit.Bukkit;

public final class LegacyDynamicServer implements DynamicServer {

    @Override
    public boolean isOnline(String name) {
        return Bukkit.getPlayerExact(name) != null;
    }
}
