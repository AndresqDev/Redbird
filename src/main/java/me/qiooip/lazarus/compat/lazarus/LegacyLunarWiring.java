package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.lunarclient.LunarModule;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class LegacyLunarWiring {

    private LegacyLunarWiring() {
    }

    public static LunarModule createModule(Plugin plugin) {
        ListenerRegistrar listenerRegistrar = new BukkitListenerRegistrar(plugin);

        return new LunarModule(
            new LegacyLunarSettings(),
            new LegacyLunarColors(),
            new LegacyLunarItems(),
            new LegacyLunarPlayers(),
            new LegacyLunarFactions(),
            new LegacyLunarGames(),
            new LegacyLunarPackets(),
            new LegacyLunarScheduler(),
            new LegacyLunarTimers(listenerRegistrar),
            new LegacyLunarEvents(listenerRegistrar)
        );
    }

    public static LunarModule createModuleIfEnabled(Plugin plugin) {
        if(!Config.LUNAR_CLIENT_API_ENABLED) return null;
        if(!Bukkit.getPluginManager().isPluginEnabled("LunarClient-API")) return null;

        return createModule(plugin);
    }
}
