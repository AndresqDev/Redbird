package me.qiooip.lazarus.modules.entitylimiter.support;

import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimiterSettings;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

import java.util.EnumSet;
import java.util.Set;

public final class FakeEntityLimiterSettings implements EntityLimiterSettings {

    public boolean spawnOnlyFromSpawners;
    public int mobLimitPerChunk = 20;
    public final Set<SpawnReason> allowedReasons = EnumSet.noneOf(SpawnReason.class);

    @Override
    public boolean mobsSpawnOnlyFromSpawners() {
        return this.spawnOnlyFromSpawners;
    }

    @Override
    public int mobLimitPerChunk() {
        return this.mobLimitPerChunk;
    }

    @Override
    public boolean isAllowedSpawnReason(SpawnReason reason) {
        return this.allowedReasons.contains(reason);
    }
}
