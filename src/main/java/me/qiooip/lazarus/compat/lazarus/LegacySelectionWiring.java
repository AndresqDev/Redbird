package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.selection.SelectionModule;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import org.bukkit.plugin.Plugin;

public final class LegacySelectionWiring {

    private LegacySelectionWiring() {
    }

    public static SelectionModule createModule(Plugin plugin) {
        return new SelectionModule(
            new LegacySelectionSettings(),
            new LegacySelectionItems(),
            new LegacySelectionGlass(),
            new LegacySelectionScheduler(),
            new LegacySelectionServer(),
            new LegacySelectionMessages(),
            new LegacySelectionLog(),
            new BukkitListenerRegistrar(plugin));
    }
}
