package me.qiooip.lazarus.modules.stattrak;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.stattrak.api.StattrakClock;
import me.qiooip.lazarus.modules.stattrak.api.StattrakDateFormatter;
import me.qiooip.lazarus.modules.stattrak.api.StattrakSettings;
import me.qiooip.lazarus.modules.stattrak.bukkit.StattrakService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class StattrakModule implements Module {

    private final StattrakService service;

    public StattrakModule(
        StattrakSettings settings,
        StattrakClock clock,
        StattrakDateFormatter dateFormatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new StattrakService(settings, clock, dateFormatter, listenerRegistrar);
    }

    @Override
    public String name() {
        return "stattrak";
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
