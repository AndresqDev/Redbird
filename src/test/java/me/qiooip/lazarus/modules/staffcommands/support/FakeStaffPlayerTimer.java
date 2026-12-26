package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffPlayerTimer implements StaffPlayerTimer {

    public boolean pvpProt;
    public boolean active;
    public final List<String> trace = new ArrayList<>();
    public int activateCount;
    public int activatePvpProtCount;
    public int duration;
    public Location location;

    @Override
    public boolean isPvpProt() {
        return this.pvpProt;
    }

    @Override
    public boolean isActive(Player player) {
        this.trace.add("isActive:" + player.getName());
        return this.active;
    }

    @Override
    public void cancel(Player player) {
        this.trace.add("cancel:" + player.getName());
        this.active = false;
    }

    @Override
    public void activate(Player player, int duration) {
        this.trace.add("activate:" + player.getName() + ":" + duration);
        this.activateCount++;
        this.duration = duration;
        this.active = true;
    }

    @Override
    public void activatePvpProt(Player player, int duration, Location location) {
        this.trace.add("activatePvpProt:" + player.getName() + ":" + duration);
        this.activatePvpProtCount++;
        this.duration = duration;
        this.location = location;
        this.active = true;
    }
}
