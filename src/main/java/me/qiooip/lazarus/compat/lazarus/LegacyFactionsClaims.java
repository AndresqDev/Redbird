package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.modules.factions.api.FactionsClaims;
import org.bukkit.entity.Player;

public final class LegacyFactionsClaims implements FactionsClaims {

    @Override
    public void removeAllClaims(Faction faction) {
        ClaimManager.getInstance().removeAllClaims(faction, ClaimChangeReason.DISBAND);
    }

    @Override
    public void removeFromMapUsers(Player player) {
        ClaimManager.getInstance().getFactionMap().removeFromMapUsers(player);
    }

    @Override
    public void saveClaims(boolean log) {
        ClaimManager.getInstance().saveClaims(log);
    }
}
