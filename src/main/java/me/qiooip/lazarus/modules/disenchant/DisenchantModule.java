package me.qiooip.lazarus.modules.disenchant;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantItems;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessages;
import me.qiooip.lazarus.modules.disenchant.bukkit.DisenchantService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class DisenchantModule implements Module {

    private final DisenchantService service;

    public DisenchantModule(
        DisenchantItems items,
        DisenchantMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new DisenchantService(items, messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "disenchant";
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
