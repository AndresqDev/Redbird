package me.qiooip.lazarus.modules.headdrop;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropDrops;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropItems;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessages;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropSettings;
import me.qiooip.lazarus.modules.headdrop.bukkit.HeadDropService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class HeadDropModule implements Module {

    private final HeadDropService service;

    public HeadDropModule(
        HeadDropSettings settings,
        HeadDropItems items,
        HeadDropDrops drops,
        HeadDropMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new HeadDropService(settings, items, drops, messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "headdrop";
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
