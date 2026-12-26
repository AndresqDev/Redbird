package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSettings;
import org.bukkit.World.Environment;

import java.util.List;
import java.util.Set;

public final class LegacyFactionsCommandsSettings implements FactionsCommandsSettings {

    @Override
    public int factionMaxAllies() {
        return Config.FACTION_MAX_ALLIES;
    }

    @Override
    public int factionMaxClaims() {
        return Config.FACTION_MAX_CLAIMS;
    }

    @Override
    public int factionClaimsPerPlayer() {
        return Config.FACTION_CLAIMS_PER_PLAYER;
    }

    @Override
    public int factionPlayerLimit() {
        return Config.FACTION_PLAYER_LIMIT;
    }

    @Override
    public boolean factionJoinWhileFrozen() {
        return Config.FACTION_JOIN_WHILE_FROZEN;
    }

    @Override
    public boolean factionLeaveWhileFrozen() {
        return Config.FACTION_LEAVE_WHILE_FROZEN;
    }

    @Override
    public boolean factionDisbandWhileFrozen() {
        return Config.FACTION_DISBAND_WHILE_FROZEN;
    }

    @Override
    public boolean factionUnclaimWhileFrozen() {
        return Config.FACTION_UNCLAIM_WHILE_FROZEN;
    }

    @Override
    public boolean factionLeaveWhileInOwnClaim() {
        return Config.FACTION_LEAVE_WHILE_IN_OWN_CLAIM;
    }

    @Override
    public boolean factionRallyIncludeYCoordinate() {
        return Config.FACTION_RALLY_INCLUDE_Y_COORDINATE;
    }

    @Override
    public boolean denyHomeTeleportFromEnemyTerritory() {
        return Config.DENY_HOME_TELEPORT_FROM_ENEMY_TERRITORY;
    }

    @Override
    public boolean pvpProtectionCanEnterOwnClaim() {
        return Config.PVP_PROTECTION_CAN_ENTER_OWN_CLAIM;
    }

    @Override
    public int homeWarmupEnemyTerritory() {
        return Config.HOME_WARMUP_ENEMY_TERRITORY;
    }

    @Override
    public int homeWarmup(Environment environment) {
        return Config.HOME_WARMUPS.get(environment);
    }

    @Override
    public int warzoneRadius(Environment environment) {
        return Config.WARZONE_RADIUS.get(environment);
    }

    @Override
    public int factionStuckWarmup() {
        return Config.FACTION_STUCK_WARMUP;
    }

    @Override
    public boolean tabEnabled() {
        return Config.TAB_ENABLED;
    }

    @Override
    public List<String> factionNameDisallowedNames() {
        return Config.FACTION_NAME_DISALLOWED_NAMES;
    }

    @Override
    public int factionNameMinimumLength() {
        return Config.FACTION_NAME_MINIMUM_LENGTH;
    }

    @Override
    public int factionNameMaximumLength() {
        return Config.FACTION_NAME_MAXIMUM_LENGTH;
    }

    @Override
    public Set<String> disabledFactionSubcommands() {
        return Config.DISABLED_FACTION_SUBCOMMANDS;
    }
}
