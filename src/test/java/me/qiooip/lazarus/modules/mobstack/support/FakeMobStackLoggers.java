package me.qiooip.lazarus.modules.mobstack.support;

import me.qiooip.lazarus.modules.mobstack.api.MobStackLoggers;
import org.bukkit.entity.Entity;

import java.util.HashSet;
import java.util.Set;

public final class FakeMobStackLoggers implements MobStackLoggers {

    public final Set<Entity> loggers = new HashSet<>();

    @Override
    public boolean isCombatLogger(Entity entity) {
        return this.loggers.contains(entity);
    }
}
