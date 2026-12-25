package me.qiooip.lazarus.modules.entitylimiter.api;

import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

public interface EntityLimiterSettings {

    boolean mobsSpawnOnlyFromSpawners();

    int mobLimitPerChunk();

    boolean isAllowedSpawnReason(SpawnReason reason);
}
