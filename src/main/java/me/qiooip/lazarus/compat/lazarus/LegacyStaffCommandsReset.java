package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.staffcommands.api.StaffReset;
import me.qiooip.lazarus.timer.TimerManager;

public final class LegacyStaffCommandsReset implements StaffReset {

    @Override
    public void log(String message) {
        Lazarus.getInstance().log(message);
    }

    @Override
    public void deletePlayerFactionClaims() {
        ClaimManager.getInstance().deleteAllPlayerFactionClaims();
    }

    @Override
    public void deleteAllPlayerFactions() {
        FactionsManager.getInstance().deleteAllPlayerFactions();
    }

    @Override
    public void resetPlayerFactionPoints() {
        FactionsManager.getInstance().resetPlayerFactionPoints();
    }

    @Override
    public void deleteAllDeathbans() {
        Lazarus.getInstance().getDeathbanManager().deleteAllDeathbans(true);
    }

    @Override
    public void deleteAllLeaderboards() {
        Lazarus.getInstance().getLeaderboardHandler().deleteAllLeaderboards();
    }

    @Override
    public void deleteAllTimers() {
        TimerManager.getInstance().deleteAllTimers();
    }
}
