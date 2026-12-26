package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.display.api.ScoreboardTimers;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.SotwTimer;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;
import org.bukkit.entity.Player;

public final class LegacyDisplayScoreboardTimers implements ScoreboardTimers {

    @Override
    public void visitActiveScoreboardTimers(Player player, ScoreboardTimerVisitor visitor) {
        for(ScoreboardTimer timer : TimerManager.getInstance().getScoreboardTimers()) {
            if(timer instanceof SystemTimer && ((SystemTimer) timer).isActive()) {
                if(timer instanceof SotwTimer) {
                    visitor.add(timer.getPlaceholder(player), timer.getScoreboardEntry(player));
                } else {
                    visitor.add(timer.getPlaceholder(), timer.getScoreboardEntry());
                }
            } else if(timer instanceof PlayerTimer && ((PlayerTimer) timer).isActive(player)) {
                visitor.add(timer.getPlaceholder(), timer.getScoreboardEntry(player));
            }
        }
    }

    @Override
    public boolean isArcherTagActive(Player player) {
        return TimerManager.getInstance().getArcherTagTimer().isActive(player);
    }

    @Override
    public void handleCustomTimer(PlayerScoreboard scoreboard) {
        TimerManager.getInstance().getCustomTimer().handleScoreboardUpdate(scoreboard);
    }
}
