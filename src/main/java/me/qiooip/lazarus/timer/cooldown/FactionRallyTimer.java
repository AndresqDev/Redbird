package me.qiooip.lazarus.timer.cooldown;

import me.qiooip.lazarus.compat.lazarus.LegacyTimersFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.timers.engine.FactionRallyTimerCore;
import me.qiooip.lazarus.timer.type.SystemTimer;

import java.util.UUID;

public class FactionRallyTimer extends SystemTimer {

    private final FactionRallyTimerCore rallyCore;

    public FactionRallyTimer(FactionRallyTimerCore core) {
        super(core);
        this.rallyCore = core;
    }

    public void activate(PlayerFaction playerFaction) {
        this.rallyCore.activate(new LegacyTimersFaction(playerFaction));
    }

    public void activate(UUID uuid) {
        this.rallyCore.activate(uuid);
    }

    public void cancel(PlayerFaction playerFaction) {
        this.rallyCore.cancel(new LegacyTimersFaction(playerFaction));
    }

    public void cancel(UUID uuid) {
        this.rallyCore.cancel(uuid);
    }

    public boolean isActive(PlayerFaction playerFaction) {
        return this.rallyCore.isActive(new LegacyTimersFaction(playerFaction));
    }

    public boolean isActive(UUID uuid) {
        return this.rallyCore.isActive(uuid);
    }
}
