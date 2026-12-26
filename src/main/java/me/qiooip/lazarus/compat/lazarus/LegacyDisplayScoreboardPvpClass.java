package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.modules.display.api.ScoreboardPvpClass;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

public final class LegacyDisplayScoreboardPvpClass implements ScoreboardPvpClass {

    @Override
    public void applyActivePvpClass(Player player, PlayerScoreboard scoreboard) {
        PvpClass pvpClass = Lazarus.getInstance().getPvpClassManager().getWarmupOrActivePvpClass(player);

        if(pvpClass != null) {
            pvpClass.applyScoreboardLines(player, scoreboard);
        }
    }
}
