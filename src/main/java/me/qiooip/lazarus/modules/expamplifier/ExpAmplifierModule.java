package me.qiooip.lazarus.modules.expamplifier;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.expamplifier.api.ExpAmplifierSettings;
import me.qiooip.lazarus.modules.expamplifier.bukkit.ExpAmplifierService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class ExpAmplifierModule implements Module {

    private final ExpAmplifierService service;

    public ExpAmplifierModule(
        ExpAmplifierSettings settings,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new ExpAmplifierService(settings, listenerRegistrar);
    }

    @Override
    public String name() {
        return "expamplifier";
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
