package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

public interface SotwSpawns {

    boolean isAllowedSpawnReason(SpawnReason reason);
}
