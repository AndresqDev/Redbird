package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.display.ScoreboardModule;
import me.qiooip.lazarus.modules.display.TabModule;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import org.bukkit.plugin.Plugin;

public final class LegacyDisplayWiring {

    private LegacyDisplayWiring() {
    }

    public static ScoreboardModule createScoreboardModule(Plugin plugin) {
        return new ScoreboardModule(
            new LegacyDisplayScoreboardSettings(),
            new LegacyDisplayScoreboardMessages(),
            new LegacyDisplayServer(),
            new LegacyDisplayScheduler(),
            new LegacyDisplayNms(),
            new LegacyDisplayFormatting(),
            new LegacyDisplayFactions(),
            new LegacyDisplayClaims(),
            new LegacyDisplayStaff(),
            new LegacyDisplayProfiles(),
            new LegacyDisplayScoreboardTimers(),
            new LegacyDisplayScoreboardAbilities(),
            new LegacyDisplayScoreboardPvpClass(),
            new LegacyDisplaySotw(),
            new LegacyDisplayGames(),
            new LegacyDisplayLunar(),
            new BukkitListenerRegistrar(plugin));
    }

    public static TabModule createTabModule(Plugin plugin) {
        TabConfig config = new LegacyTabConfig(Lazarus.getInstance().getTabFile());

        return new TabModule(
            config,
            new LegacyDisplayServer(),
            new LegacyDisplayScheduler(),
            new LegacyDisplayNms(),
            new LegacyDisplayFormatting(),
            new LegacyDisplayFactions(),
            new LegacyDisplayClaims(),
            new LegacyDisplayStaff(),
            new LegacyDisplayProfiles(),
            new LegacyDisplayGames(),
            new BukkitListenerRegistrar(plugin));
    }
}
