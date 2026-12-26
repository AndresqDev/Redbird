package me.qiooip.lazarus.modules.factions.commands.api;

import org.bukkit.World.Environment;

import java.util.List;
import java.util.Set;

public interface FactionsCommandsSettings {

    int factionMaxAllies();

    int factionMaxClaims();

    int factionClaimsPerPlayer();

    int factionPlayerLimit();

    boolean factionJoinWhileFrozen();

    boolean factionLeaveWhileFrozen();

    boolean factionDisbandWhileFrozen();

    boolean factionUnclaimWhileFrozen();

    boolean factionLeaveWhileInOwnClaim();

    boolean factionRallyIncludeYCoordinate();

    boolean denyHomeTeleportFromEnemyTerritory();

    boolean pvpProtectionCanEnterOwnClaim();

    int homeWarmupEnemyTerritory();

    int homeWarmup(Environment environment);

    int warzoneRadius(Environment environment);

    int factionStuckWarmup();

    boolean tabEnabled();

    List<String> factionNameDisallowedNames();

    int factionNameMinimumLength();

    int factionNameMaximumLength();

    Set<String> disabledFactionSubcommands();
}
