package me.qiooip.lazarus.modules.portal;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.portal.api.PortalClaims;
import me.qiooip.lazarus.modules.portal.api.PortalSettings;
import me.qiooip.lazarus.modules.portal.bukkit.PortalService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class PortalModule implements Module {

    private final PortalService service;

    public PortalModule(PortalSettings settings, PortalClaims claims,
                        ListenerRegistrar listenerRegistrar) {
        this.service = new PortalService(settings, claims, listenerRegistrar);
    }

    @Override
    public String name() {
        return "portal";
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
