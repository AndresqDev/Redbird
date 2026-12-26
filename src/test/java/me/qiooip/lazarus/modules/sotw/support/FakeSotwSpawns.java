package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwSpawns;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

import java.util.EnumSet;
import java.util.Set;

public final class FakeSotwSpawns implements SotwSpawns {

    public final Set<SpawnReason> allowed = EnumSet.noneOf(SpawnReason.class);
    public int calls;
    public SpawnReason lastReason;

    @Override
    public boolean isAllowedSpawnReason(SpawnReason reason) {
        this.calls++;
        this.lastReason = reason;
        return this.allowed.contains(reason);
    }
}
