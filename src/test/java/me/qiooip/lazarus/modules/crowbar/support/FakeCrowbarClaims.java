package me.qiooip.lazarus.modules.crowbar.support;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeCrowbarClaims implements CrowbarClaims {

    public boolean warzone;
    public boolean systemClaim;
    public boolean protectedOtherFaction;
    public String displayName = "FactionDisplay";
    public final List<Location> locations = new ArrayList<>();
    public final List<Player> players = new ArrayList<>();

    @Override
    public boolean isWarzone(Location location) {
        this.locations.add(location);
        return this.warzone;
    }

    @Override
    public boolean isSystemClaim(Location location) {
        this.locations.add(location);
        return this.systemClaim;
    }

    @Override
    public boolean isProtectedOtherFaction(Player player, Location location) {
        this.players.add(player);
        this.locations.add(location);
        return this.protectedOtherFaction;
    }

    @Override
    public String displayName(Player player, Location location) {
        this.players.add(player);
        this.locations.add(location);
        return this.displayName;
    }
}
