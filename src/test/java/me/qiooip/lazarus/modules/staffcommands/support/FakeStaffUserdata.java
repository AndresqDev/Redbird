package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffUserdata;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffUserdata implements StaffUserdata {

    public final List<String> lastDeaths = new ArrayList<>();
    public final List<String> lastKills = new ArrayList<>();
    public List<String> trace = new ArrayList<>();
    public boolean reclaimResult;
    public int lastDeathsCalls;
    public int lastKillsCalls;

    @Override
    public List<String> lastDeaths(Player player) {
        this.lastDeathsCalls++;
        this.trace.add("lastDeaths:" + player.getName());
        return this.lastDeaths;
    }

    @Override
    public List<String> lastKills(Player player) {
        this.lastKillsCalls++;
        this.trace.add("lastKills:" + player.getName());
        return this.lastKills;
    }

    @Override
    public boolean setReclaimUsed(Player player, boolean used) {
        this.trace.add("setReclaimUsed:" + player.getName() + ":" + used);
        return this.reclaimResult;
    }

    @Override
    public void deleteAllUserdata() {
        this.trace.add("deleteAllUserdata");
    }
}
