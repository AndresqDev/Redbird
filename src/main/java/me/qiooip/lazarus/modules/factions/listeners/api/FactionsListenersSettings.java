package me.qiooip.lazarus.modules.factions.listeners.api;

import org.bukkit.World.Environment;

public interface FactionsListenersSettings {

    boolean kitmapModeEnabled();

    int warzoneBreakAfterOverworld();

    int warzoneBreakAfterNether();

    boolean factionClaimLiquidFlowFromWildernessToClaims();

    boolean spawnMobsInWarzone();

    boolean abilitiesDenyUsageWorld(Environment environment);

    boolean abilitiesDenyUsageDistanceEnabled(Environment environment);

    int abilitiesDenyUsageDistanceBlocks(Environment environment);

    boolean pvpProtectionCanEnterOwnClaim();

    boolean factionPlayersTakeOwnDamage();

    int factionMaxAllies();

    boolean factionAllyFriendlyFire();

    String allyColor();

    int factionTopKill();
}
