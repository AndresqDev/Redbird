package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersScoreboard;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacyTimersScoreboard implements TimersScoreboard {

    @Override
    public void updateTabRelations(Player player, boolean lunarOnly) {
        ScoreboardManager.getInstance().updateTabRelations(player, lunarOnly);
    }

    @Override
    public void updateTabRelationsOnline(boolean lunarOnly) {
        ScoreboardManager.getInstance().updateTabRelations(Bukkit.getOnlinePlayers(), lunarOnly);
    }
}
