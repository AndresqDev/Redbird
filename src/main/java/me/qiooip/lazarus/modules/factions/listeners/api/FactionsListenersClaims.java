package me.qiooip.lazarus.modules.factions.listeners.api;

import me.qiooip.lazarus.factions.Faction;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface FactionsListenersClaims {

    Faction getFactionAt(Location location);

    ClaimView getClaimAt(Location location);

    Location getSafeLocation(Player player);

    Location getSafeLocation(ClaimView claim);

    interface ClaimView {

        Faction getOwner();

        boolean contains(Location location);
    }
}
