package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.CombatTagTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.entity.Player;

public class CombatTagTimer extends PlayerTimer implements ScoreboardTimer {

    private final CombatTagTimerCore combatCore;

    public CombatTagTimer(CombatTagTimerCore core) {
        super(core);
        this.combatCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.combatCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.combatCore.scoreboardEntry(player);
    }
}
