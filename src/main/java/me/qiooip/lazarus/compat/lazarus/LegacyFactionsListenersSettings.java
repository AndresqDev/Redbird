package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersSettings;
import org.bukkit.World.Environment;

public final class LegacyFactionsListenersSettings implements FactionsListenersSettings {

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public int warzoneBreakAfterOverworld() {
        return Config.FACTION_WARZONE_BREAK_AFTER_OVERWORLD;
    }

    @Override
    public int warzoneBreakAfterNether() {
        return Config.FACTION_WARZONE_BREAK_AFTER_NETHER;
    }

    @Override
    public boolean factionClaimLiquidFlowFromWildernessToClaims() {
        return Config.FACTION_CLAIM_LIQUID_FLOW_FROM_WILDERNESS_TO_CLAIMS;
    }

    @Override
    public boolean spawnMobsInWarzone() {
        return Config.SPAWN_MOBS_IN_WARZONE;
    }

    @Override
    public boolean abilitiesDenyUsageWorld(Environment environment) {
        return Config.ABILITIES_DENY_USAGE_WORLD.get(environment);
    }

    @Override
    public boolean abilitiesDenyUsageDistanceEnabled(Environment environment) {
        return Config.ABILITIES_DENY_USAGE_DISTANCE_ENABLED.get(environment);
    }

    @Override
    public int abilitiesDenyUsageDistanceBlocks(Environment environment) {
        return Config.ABILITIES_DENY_USAGE_DISTANCE_BLOCKS.get(environment);
    }

    @Override
    public boolean pvpProtectionCanEnterOwnClaim() {
        return Config.PVP_PROTECTION_CAN_ENTER_OWN_CLAIM;
    }

    @Override
    public boolean factionPlayersTakeOwnDamage() {
        return Config.FACTION_PLAYERS_TAKE_OWN_DAMAGE;
    }

    @Override
    public int factionMaxAllies() {
        return Config.FACTION_MAX_ALLIES;
    }

    @Override
    public boolean factionAllyFriendlyFire() {
        return Config.FACTION_ALLY_FRIENDLY_FIRE;
    }

    @Override
    public String allyColor() {
        return Config.ALLY_COLOR;
    }

    @Override
    public int factionTopKill() {
        return Config.FACTION_TOP_KILL;
    }
}
