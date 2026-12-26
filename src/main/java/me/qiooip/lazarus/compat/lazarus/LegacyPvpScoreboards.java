package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.PvpScoreboards;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import org.bukkit.entity.Player;

public final class LegacyPvpScoreboards implements PvpScoreboards {

    @Override
    public void updateTabRelations(Player player, boolean lunarOnly) {
        ScoreboardManager.getInstance().updateTabRelations(player, lunarOnly);
    }
}
