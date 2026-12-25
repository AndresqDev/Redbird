package me.qiooip.lazarus.modules.entitylimiter;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimiterSettings;
import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimits;
import me.qiooip.lazarus.modules.entitylimiter.bukkit.EntityLimiterService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class EntityLimiterModule implements Module {

    private final EntityLimiterService service;

    public EntityLimiterModule(EntityLimits limits, EntityLimiterSettings settings,
                               ListenerRegistrar listenerRegistrar) {
        this.service = new EntityLimiterService(limits, settings, listenerRegistrar);
    }

    @Override
    public String name() {
        return "entitylimiter";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
