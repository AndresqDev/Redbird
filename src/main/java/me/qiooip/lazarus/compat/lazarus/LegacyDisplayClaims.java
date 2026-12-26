package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import org.bukkit.entity.Player;

public final class LegacyDisplayClaims implements DisplayClaims {

    @Override
    public Faction getFactionAt(Player player) {
        return ClaimManager.getInstance().getFactionAt(player);
    }
}
