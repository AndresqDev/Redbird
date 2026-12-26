package me.qiooip.lazarus.modules.display.scoreboard;

import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

public interface ScoreboardLookup {

    PlayerScoreboard getPlayerScoreboard(Player player);

    boolean isStaffSb(Player player);
}
