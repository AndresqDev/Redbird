package me.qiooip.lazarus.modules.border;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.border.api.BorderMessages;
import me.qiooip.lazarus.modules.border.api.BorderSettings;
import me.qiooip.lazarus.modules.border.bukkit.BorderService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class BorderModule implements Module {

    private final BorderService service;

    public BorderModule(
        BorderSettings settings,
        BorderMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new BorderService(settings, messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "border";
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
