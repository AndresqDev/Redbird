package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.factions.api.TerritoryQuery;
import org.bukkit.entity.Player;

public final class LegacyTerritoryQuery implements TerritoryQuery {

    private final ClaimManager claimManager;

    public LegacyTerritoryQuery(ClaimManager claimManager) {
        this.claimManager = claimManager;
    }

    @Override
    public boolean isSafeZone(Player player) {
        return this.claimManager.getFactionAt(player).isSafezone();
    }
}
