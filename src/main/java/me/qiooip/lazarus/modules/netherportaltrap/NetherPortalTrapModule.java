package me.qiooip.lazarus.modules.netherportaltrap;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessages;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapScheduler;
import me.qiooip.lazarus.modules.netherportaltrap.bukkit.NetherPortalTrapService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class NetherPortalTrapModule implements Module {

    private final NetherPortalTrapService service;

    public NetherPortalTrapModule(
        NetherPortalTrapMessages messages,
        NetherPortalTrapScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new NetherPortalTrapService(messages, scheduler, listenerRegistrar);
    }

    @Override
    public String name() {
        return "netherportaltrap";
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
