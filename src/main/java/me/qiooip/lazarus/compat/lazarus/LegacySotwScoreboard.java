package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwScoreboard;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacySotwScoreboard implements SotwScoreboard {

    @Override
    public void updateAll() {
        ScoreboardManager.getInstance().updateTabRelations(Bukkit.getOnlinePlayers(), false);
    }

    @Override
    public void update(Player player) {
        ScoreboardManager.getInstance().updateTabRelations(player, false);
    }
}
