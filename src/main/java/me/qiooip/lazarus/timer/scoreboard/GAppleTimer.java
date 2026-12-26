package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.GAppleTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.entity.Player;

public class GAppleTimer extends PlayerTimer implements ScoreboardTimer {

    private final GAppleTimerCore gappleCore;

    public GAppleTimer(GAppleTimerCore core) {
        super(core);
        this.gappleCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.gappleCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.gappleCore.scoreboardEntry(player);
    }
}
