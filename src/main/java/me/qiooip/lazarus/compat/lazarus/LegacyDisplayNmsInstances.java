package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.display.api.DisplayClient;
import me.qiooip.lazarus.modules.display.nms.DisplayNmsFactory;
import me.qiooip.lazarus.modules.display.nms.ScoreboardBase_1_7;
import me.qiooip.lazarus.modules.display.nms.ScoreboardBase_1_8;
import me.qiooip.lazarus.modules.display.nms.TabReflection_1_7;
import me.qiooip.lazarus.modules.display.nms.TabReflection_1_8;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.tab.PlayerTab;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

public final class LegacyDisplayNmsInstances {

    private LegacyDisplayNmsInstances() {
    }

    public static PlayerScoreboard scoreboard1_7(Player player) {
        return createFactory(false).newPlayerScoreboard(player);
    }

    public static PlayerScoreboard scoreboard1_8(Player player) {
        return createFactory(true).newPlayerScoreboard(player);
    }

    public static PlayerTab tab1_7(Player player) {
        return createFactory(false).newPlayerTab(player);
    }

    public static PlayerTab tab1_8(Player player) {
        return createFactory(true).newPlayerTab(player);
    }

    public static Scoreboard playerScoreboard1_7(Player player) {
        return ScoreboardBase_1_7.playerScoreboard(player);
    }

    public static Scoreboard playerScoreboard1_8(Player player) {
        return ScoreboardBase_1_8.playerScoreboard(player);
    }

    public static DisplayClient client() {
        return new LegacyDisplayNms();
    }

    public static Object blankSkin_1_7() {
        return TabReflection_1_7.BLANK_SKIN;
    }

    public static Object blankSkin_1_8() {
        return TabReflection_1_8.BLANK_SKIN;
    }

    private static DisplayNmsFactory createFactory(boolean spigot18) {
        return new DisplayNmsFactory(spigot18,
            new LegacyDisplayScoreboardSettings(),
            new LegacyDisplayFactions(),
            new LegacyDisplayScoreboardTimers(),
            new LegacyDisplaySotw(),
            new LegacyDisplayStaff(),
            new LegacyDisplayLunar(),
            new LegacyDisplayFormatting(),
            new LegacyDisplayServer(),
            new LegacyDisplayScheduler(),
            new LegacyDisplayNms());
    }
}
