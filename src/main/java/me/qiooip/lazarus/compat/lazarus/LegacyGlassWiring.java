package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.glass.GlassModule;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import org.bukkit.plugin.Plugin;

public final class LegacyGlassWiring {

    private LegacyGlassWiring() {
    }

    public static GlassModule createModule(Plugin plugin) {
        return new GlassModule(
            new LegacyGlassSettings(),
            new LegacyGlassClaims(),
            new LegacyGlassFactions(),
            new LegacyGlassTimers(),
            new LegacyGlassScheduler(),
            new LegacyGlassWorld(),
            new LegacyGlassPlayers(),
            new BukkitListenerRegistrar(plugin));
    }
}
