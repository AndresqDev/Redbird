package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.display.ScoreboardModule;
import me.qiooip.lazarus.modules.display.TabModule;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.modules.display.scoreboard.ScoreboardLookup;
import me.qiooip.lazarus.modules.display.scoreboard.ScoreboardUpdaterImpl;
import me.qiooip.lazarus.modules.display.tab.TabLookup;
import me.qiooip.lazarus.modules.display.tab.TabUpdaterImpl;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.scoreboard.task.ScoreboardUpdater;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.TabManager;
import me.qiooip.lazarus.tab.task.TabUpdater;
import org.bukkit.entity.Player;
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

    public static ScoreboardUpdater createScoreboardUpdater(ScoreboardManager manager) {
        ScoreboardLookup lookup = new ScoreboardLookup() {
            @Override
            public PlayerScoreboard getPlayerScoreboard(Player player) {
                return manager.getPlayerScoreboard(player);
            }

            @Override
            public boolean isStaffSb(Player player) {
                return manager.isStaffSb(player);
            }
        };

        return new ScoreboardUpdaterImpl(
            lookup,
            new LegacyDisplayScoreboardSettings(),
            new LegacyDisplayServer(),
            new LegacyDisplayProfiles(),
            new LegacyDisplayClaims(),
            new LegacyDisplayGames(),
            new LegacyDisplayScoreboardTimers(),
            new LegacyDisplayFactions(),
            new LegacyDisplayScoreboardPvpClass(),
            new LegacyDisplayScoreboardAbilities(),
            new LegacyDisplayFormatting(),
            new LegacyDisplayStaff(),
            new LegacyDisplayScheduler());
    }

    public static TabUpdater createTabUpdater(TabManager manager) {
        TabLookup lookup = new TabLookup() {
            @Override
            public PlayerTab getTab(Player player) {
                return manager.getTab(player);
            }
        };

        return new TabUpdaterImpl(
            lookup,
            new LegacyTabConfig(Lazarus.getInstance().getTabFile()),
            new LegacyDisplayServer(),
            new LegacyDisplayScheduler(),
            new LegacyDisplayFormatting(),
            new LegacyDisplayFactions(),
            new LegacyDisplayClaims(),
            new LegacyDisplayStaff(),
            new LegacyDisplayProfiles(),
            new LegacyDisplayGames());
    }
}
