package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.PvpProtTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class PvpProtTimer extends PlayerTimer implements ScoreboardTimer {

    private final PvpProtTimerCore pvpCore;

    public PvpProtTimer(PvpProtTimerCore core) {
        super(core);
        this.pvpCore = core;
    }

    public void clearPvpProtections() {
        this.pvpCore.clearPvpProtections();
    }

    public void activate(Player player, Location location) {
        this.pvpCore.activate(player, location);
    }

    public void activate(Player player, int delay, Location location) {
        this.pvpCore.activate(player, delay, location);
    }

    public void pause(Player player, boolean pause) {
        this.pvpCore.pause(player, pause);
    }

    public void pause(Player player, boolean pause, Location location) {
        this.pvpCore.pause(player, pause, location);
    }

    @Override
    public String getPlaceholder() {
        return this.pvpCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.pvpCore.scoreboardEntry(player);
    }
}
