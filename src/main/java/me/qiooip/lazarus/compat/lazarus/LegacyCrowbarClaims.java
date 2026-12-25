package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyCrowbarClaims implements CrowbarClaims {

    @Override
    public boolean isWarzone(Location location) {
        return ClaimManager.getInstance().getFactionAt(location) instanceof WarzoneFaction;
    }

    @Override
    public boolean isSystemClaim(Location location) {
        return ClaimManager.getInstance().getFactionAt(location) instanceof SystemFaction;
    }

    @Override
    public boolean isProtectedOtherFaction(Player player, Location location) {
        Faction factionAt = ClaimManager.getInstance().getFactionAt(location);
        PlayerFaction playerFaction = FactionsManager.getInstance().getPlayerFaction(player);

        return factionAt instanceof PlayerFaction && factionAt != playerFaction
            && !((PlayerFaction) factionAt).isRaidable();
    }

    @Override
    public String displayName(Player player, Location location) {
        return ClaimManager.getInstance().getFactionAt(location).getDisplayName(player);
    }
}
