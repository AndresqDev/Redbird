package me.qiooip.lazarus.timer.cooldown;

import me.qiooip.lazarus.compat.lazarus.LegacyTimersFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.timers.engine.DtrRegenTimerCore;
import me.qiooip.lazarus.timer.type.SystemTimer;

public class DtrRegenTimer extends SystemTimer {

    private final DtrRegenTimerCore dtrCore;

    public DtrRegenTimer(DtrRegenTimerCore core) {
        super(core);
        this.dtrCore = core;
    }

    @Override
    public void cancel() {
        this.dtrCore.cancel();
    }

    public void startRegenTask() {
        this.dtrCore.startRegenTask();
    }

    public void addFaction(PlayerFaction playerFaction, double factionDtr) {
        this.dtrCore.addFaction(new LegacyTimersFaction(playerFaction), factionDtr);
    }

    public void removeFaction(PlayerFaction playerFaction) {
        this.dtrCore.removeFaction(new LegacyTimersFaction(playerFaction));
    }
}
