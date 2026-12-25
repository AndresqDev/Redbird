package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimiterSettings;
import me.qiooip.lazarus.utils.ServerUtils;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

public final class LegacyEntityLimiterSettings implements EntityLimiterSettings {

    @Override
    public boolean mobsSpawnOnlyFromSpawners() {
        return Config.MOBS_SPAWN_ONLY_FROM_SPAWNERS;
    }

    @Override
    public int mobLimitPerChunk() {
        return Config.MOB_LIMIT_PER_CHUNK;
    }

    @Override
    public boolean isAllowedSpawnReason(SpawnReason reason) {
        return ServerUtils.ALLOWED_SPAWN_REASONS.contains(reason);
    }
}
