package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.factions.api.GlassClaims;
import org.bukkit.World;

import java.util.Set;

public final class LegacyGlassClaims implements GlassClaims {

    @Override
    public Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2) {
        return ClaimManager.getInstance().getClaimsInSelection(world, x1, x2, z1, z2);
    }
}
