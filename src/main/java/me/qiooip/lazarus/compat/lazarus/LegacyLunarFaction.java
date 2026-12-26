package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFaction;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public final class LegacyLunarFaction implements LunarFaction {

    private final PlayerFaction faction;

    public LegacyLunarFaction(PlayerFaction faction) {
        this.faction = Objects.requireNonNull(faction, "faction");
    }

    @Override
    public List<Player> getOnlinePlayers() {
        return this.faction.getOnlinePlayers();
    }

    @Override
    public Location getHome() {
        return this.faction.getHome();
    }

    @Override
    public Location getRallyLocation() {
        return this.faction.getRallyLocation();
    }

    @Override
    public Location getFocusedHome() {
        if(this.faction.getFocusedFaction() == null) return null;

        PlayerFaction focused = this.faction.getFocusedAsFaction();
        return focused != null ? focused.getHome() : null;
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof LegacyLunarFaction)) return false;

        LegacyLunarFaction legacy = (LegacyLunarFaction) other;
        return this.faction.equals(legacy.faction);
    }

    @Override
    public int hashCode() {
        return this.faction.hashCode();
    }
}
