package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.claim.Claim;
import org.bukkit.World;

import java.util.Set;

public interface FactionMapClaims {

    Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2);
}
