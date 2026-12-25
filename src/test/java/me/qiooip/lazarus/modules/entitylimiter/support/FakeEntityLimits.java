package me.qiooip.lazarus.modules.entitylimiter.support;

import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimits;
import org.bukkit.entity.EntityType;

import java.util.EnumSet;
import java.util.Set;

public final class FakeEntityLimits implements EntityLimits {

    public final Set<EntityType> disabled = EnumSet.noneOf(EntityType.class);
    public int loadCalls;

    @Override
    public Set<EntityType> load() {
        this.loadCalls++;
        return EnumSet.copyOf(this.disabled);
    }
}
