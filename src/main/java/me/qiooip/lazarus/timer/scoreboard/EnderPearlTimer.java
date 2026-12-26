package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.EnderPearlTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.entity.Player;

public class EnderPearlTimer extends PlayerTimer implements ScoreboardTimer {

    private final EnderPearlTimerCore pearlCore;

    public EnderPearlTimer(EnderPearlTimerCore core) {
        super(core);
        this.pearlCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.pearlCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.pearlCore.scoreboardEntry(player);
    }
}
