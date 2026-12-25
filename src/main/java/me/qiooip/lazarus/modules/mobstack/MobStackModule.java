package me.qiooip.lazarus.modules.mobstack;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.mobstack.api.MobStackLoggers;
import me.qiooip.lazarus.modules.mobstack.api.MobStackSettings;
import me.qiooip.lazarus.modules.mobstack.api.MobStackWorlds;
import me.qiooip.lazarus.modules.mobstack.bukkit.MobStackService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class MobStackModule implements Module {

    private final MobStackService service;

    public MobStackModule(MobStackSettings settings, MobStackLoggers loggers,
                          MobStackWorlds worlds, ListenerRegistrar listenerRegistrar) {
        this.service = new MobStackService(settings, loggers, worlds, listenerRegistrar);
    }

    @Override
    public String name() {
        return "mobstack";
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
