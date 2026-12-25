package me.qiooip.lazarus.modules.cobwebremover;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverClock;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverScheduler;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverSettings;
import me.qiooip.lazarus.modules.cobwebremover.bukkit.CobwebRemoverService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class CobwebRemoverModule implements Module {

    private final CobwebRemoverService service;

    public CobwebRemoverModule(
        CobwebRemoverSettings settings,
        CobwebRemoverClock clock,
        CobwebRemoverScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new CobwebRemoverService(settings, clock, scheduler, listenerRegistrar);
    }

    @Override
    public String name() {
        return "cobwebremover";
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
