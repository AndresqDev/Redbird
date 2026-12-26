package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarFaction;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class FakeLunarFaction implements LunarFaction {

    private final UUID id;
    public final List<Player> online = new ArrayList<>();
    public Location home;
    public Location rallyLocation;
    public Location focusedHome;
    public int focusedHomeCalls;

    public FakeLunarFaction(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return this.id;
    }

    @Override
    public List<Player> getOnlinePlayers() {
        return this.online;
    }

    @Override
    public Location getHome() {
        return this.home;
    }

    @Override
    public Location getRallyLocation() {
        return this.rallyLocation;
    }

    @Override
    public Location getFocusedHome() {
        this.focusedHomeCalls++;
        return this.focusedHome;
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof FakeLunarFaction)) return false;

        FakeLunarFaction faction = (FakeLunarFaction) other;
        return Objects.equals(this.id, faction.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.id);
    }
}
