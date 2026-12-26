package me.qiooip.lazarus.modules.display.api;

import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

public interface ScoreboardPvpClass {

    void applyActivePvpClass(Player player, PlayerScoreboard scoreboard);
}
