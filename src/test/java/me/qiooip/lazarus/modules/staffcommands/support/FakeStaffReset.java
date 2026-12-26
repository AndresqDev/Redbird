package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffReset;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffReset implements StaffReset {

    public List<String> trace = new ArrayList<>();

    @Override
    public void log(String message) {
        this.trace.add("log:" + message);
    }

    @Override
    public void deletePlayerFactionClaims() {
        this.trace.add("deletePlayerFactionClaims");
    }

    @Override
    public void deleteAllPlayerFactions() {
        this.trace.add("deleteAllPlayerFactions");
    }

    @Override
    public void resetPlayerFactionPoints() {
        this.trace.add("resetPlayerFactionPoints");
    }

    @Override
    public void deleteAllDeathbans() {
        this.trace.add("deleteAllDeathbans");
    }

    @Override
    public void deleteAllLeaderboards() {
        this.trace.add("deleteAllLeaderboards");
    }

    @Override
    public void deleteAllTimers() {
        this.trace.add("deleteAllTimers");
    }
}
