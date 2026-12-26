package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwSpawns;
import me.qiooip.lazarus.utils.ServerUtils;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

public final class LegacySotwSpawns implements SotwSpawns {

    @Override
    public boolean isAllowedSpawnReason(SpawnReason reason) {
        return ServerUtils.ALLOWED_SPAWN_REASONS.contains(reason);
    }
}
