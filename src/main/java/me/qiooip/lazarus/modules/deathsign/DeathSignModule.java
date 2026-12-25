package me.qiooip.lazarus.modules.deathsign;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignClock;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignDateFormatter;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignItems;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignSettings;
import me.qiooip.lazarus.modules.deathsign.bukkit.DeathSignService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class DeathSignModule implements Module {

    private final DeathSignService service;

    public DeathSignModule(
        DeathSignSettings settings,
        DeathSignItems items,
        DeathSignClock clock,
        DeathSignDateFormatter dateFormatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new DeathSignService(settings, items, clock, dateFormatter,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "deathsign";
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
