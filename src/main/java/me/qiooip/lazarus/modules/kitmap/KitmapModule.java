package me.qiooip.lazarus.modules.kitmap;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.kitmap.api.KitmapClaims;
import me.qiooip.lazarus.modules.kitmap.api.KitmapCommands;
import me.qiooip.lazarus.modules.kitmap.api.KitmapMessages;
import me.qiooip.lazarus.modules.kitmap.api.KitmapScheduler;
import me.qiooip.lazarus.modules.kitmap.api.KitmapSettings;
import me.qiooip.lazarus.modules.kitmap.api.KitmapTimers;
import me.qiooip.lazarus.modules.kitmap.api.KitmapWorlds;
import me.qiooip.lazarus.modules.kitmap.bukkit.KitmapService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class KitmapModule implements Module {

    private final KitmapService service;

    public KitmapModule(
        KitmapSettings settings,
        KitmapTimers timers,
        KitmapClaims claims,
        KitmapCommands commands,
        KitmapMessages messages,
        KitmapScheduler scheduler,
        KitmapWorlds worlds,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new KitmapService(settings, timers, claims, commands, messages,
            scheduler, worlds, listenerRegistrar);
    }

    @Override
    public String name() {
        return "kitmap";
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
