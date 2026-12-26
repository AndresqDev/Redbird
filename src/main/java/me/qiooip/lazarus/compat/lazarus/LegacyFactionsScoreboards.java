package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.FactionsScoreboards;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import org.bukkit.entity.Player;

import java.util.List;

public final class LegacyFactionsScoreboards implements FactionsScoreboards {

    @Override
    public void updateTabRelations(List<Player> updateFor, List<Player> toUpdate, boolean lunarOnly) {
        ScoreboardManager.getInstance().updateTabRelations(updateFor, toUpdate, lunarOnly);
    }
}
