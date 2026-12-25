package me.qiooip.lazarus.modules.enderpearl;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlMessages;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlSettings;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTags;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTimers;
import me.qiooip.lazarus.modules.enderpearl.bukkit.EnderPearlService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class EnderPearlModule implements Module {

    private final EnderPearlService service;
    private final ListenerRegistrar listenerRegistrar;

    public EnderPearlModule(
        EnderPearlSettings settings,
        EnderPearlTimers timers,
        EnderPearlAbilities abilities,
        EnderPearlTags tags,
        EnderPearlMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.listenerRegistrar = listenerRegistrar;
        this.service = new EnderPearlService(settings, timers, abilities, tags, messages,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "enderpearl";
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
