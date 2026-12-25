package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.kitmap.api.KitmapClaims;
import org.bukkit.entity.Player;

public final class LegacyKitmapClaims implements KitmapClaims {

    @Override
    public boolean isSafezone(Player player) {
        return ClaimManager.getInstance().getFactionAt(player).isSafezone();
    }
}
