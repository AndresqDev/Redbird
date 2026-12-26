package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.sotw.api.SotwClaims;
import org.bukkit.Location;

public final class LegacySotwClaims implements SotwClaims {

    @Override
    public boolean isSameFaction(Location from, Location to) {
        Faction toFaction = ClaimManager.getInstance().getFactionAt(to);
        return ClaimManager.getInstance().getFactionAt(from) == toFaction;
    }

    @Override
    public boolean isSafezone(Location location) {
        return ClaimManager.getInstance().getFactionAt(location).isSafezone();
    }
}
