package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.ArcherTagTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.entity.Player;

public class ArcherTagTimer extends PlayerTimer implements ScoreboardTimer {

    private final ArcherTagTimerCore archerCore;

    public ArcherTagTimer(ArcherTagTimerCore core) {
        super(core);
        this.archerCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.archerCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.archerCore.scoreboardEntry(player);
    }
}
