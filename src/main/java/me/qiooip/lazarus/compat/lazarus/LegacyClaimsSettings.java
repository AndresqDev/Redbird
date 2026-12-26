package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.api.ClaimsSettings;
import org.bukkit.World.Environment;

public final class LegacyClaimsSettings implements ClaimsSettings {

    @Override
    public int warzoneRadius(Environment environment) {
        return Config.WARZONE_RADIUS.get(environment);
    }

    @Override
    public boolean claimsMustBeConnected() {
        return Config.FACTION_CLAIMS_MUST_BE_CONNECTED;
    }

    @Override
    public int claimBuffer() {
        return Config.FACTION_CLAIM_BUFFER;
    }

    @Override
    public boolean claimBufferIgnoreRoads() {
        return Config.FACTION_CLAIM_BUFFER_IGNORE_ROADS;
    }

    @Override
    public double claimPricePerBlock() {
        return Config.FACTION_CLAIM_PRICE_PER_BLOCK;
    }

    @Override
    public double unclaimPriceMultiplier() {
        return Config.FACTION_UNCLAIM_PRICE_MULTIPLIER;
    }

    @Override
    public int minClaimSize() {
        return Config.FACTION_MIN_CLAIM_SIZE;
    }

    @Override
    public int maxClaimSize() {
        return Config.FACTION_MAX_CLAIM_SIZE;
    }

    @Override
    public int mapRadius() {
        return Config.FACTION_MAP_RADIUS;
    }
}
