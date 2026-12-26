package me.qiooip.lazarus.modules.display.api;

import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

public interface ScoreboardTimers {

    void visitActiveScoreboardTimers(Player player, ScoreboardTimerVisitor visitor);

    boolean isArcherTagActive(Player player);

    void handleCustomTimer(PlayerScoreboard scoreboard);

    interface ScoreboardTimerVisitor {

        void add(String placeholder, String entry);
    }
}
