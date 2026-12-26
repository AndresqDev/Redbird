package me.qiooip.lazarus.timer.abilities;

import me.qiooip.lazarus.modules.timers.engine.GlobalAbilitiesTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.entity.Player;

public class GlobalAbilitiesTimer extends PlayerTimer implements ScoreboardTimer {

    private final GlobalAbilitiesTimerCore globalCore;

    public GlobalAbilitiesTimer(GlobalAbilitiesTimerCore core) {
        super(core);
        this.globalCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.globalCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.globalCore.scoreboardEntry(player);
    }
}
