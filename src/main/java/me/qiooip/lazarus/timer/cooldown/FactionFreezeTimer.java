package me.qiooip.lazarus.timer.cooldown;

import me.qiooip.lazarus.compat.lazarus.LegacyTimersFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.timers.engine.FactionFreezeTimerCore;
import me.qiooip.lazarus.timer.type.SystemTimer;

import java.util.UUID;

public class FactionFreezeTimer extends SystemTimer {

    private final FactionFreezeTimerCore freezeCore;

    public FactionFreezeTimer(FactionFreezeTimerCore core) {
        super(core);
        this.freezeCore = core;
    }

    public void activate(PlayerFaction playerFaction) {
        this.freezeCore.activate(new LegacyTimersFaction(playerFaction));
    }

    public void activate(PlayerFaction playerFaction, int delay) {
        this.freezeCore.activate(new LegacyTimersFaction(playerFaction), delay);
    }

    public void cancel(PlayerFaction playerFaction) {
        this.freezeCore.cancel(new LegacyTimersFaction(playerFaction));
    }

    public void cancel(UUID uuid) {
        this.freezeCore.cancel(uuid);
    }

    public boolean isActive(PlayerFaction playerFaction) {
        return this.freezeCore.isActive(new LegacyTimersFaction(playerFaction));
    }

    public boolean isActive(UUID uuid) {
        return this.freezeCore.isActive(uuid);
    }

    public long getCooldown(PlayerFaction playerFaction) {
        return this.freezeCore.getCooldown(new LegacyTimersFaction(playerFaction));
    }
}
