package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.ConquestFaction;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.modules.dynamic.api.DynamicClaims;
import org.bukkit.Location;
import org.bukkit.block.Block;

public final class LegacyDynamicClaims implements DynamicClaims {

    @Override
    public boolean isKothOrConquestAt(Block block) {
        Faction factionAt = ClaimManager.getInstance().getFactionAt(block);
        return factionAt instanceof KothFaction || factionAt instanceof ConquestFaction;
    }

    @Override
    public boolean isSafezone(Location location) {
        return ClaimManager.getInstance().getFactionAt(location).isSafezone();
    }
}
