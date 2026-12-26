package me.qiooip.lazarus.modules.dynamic;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.dynamic.api.DynamicBroadcasts;
import me.qiooip.lazarus.modules.dynamic.api.DynamicChat;
import me.qiooip.lazarus.modules.dynamic.api.DynamicClaims;
import me.qiooip.lazarus.modules.dynamic.api.DynamicColors;
import me.qiooip.lazarus.modules.dynamic.api.DynamicEvents;
import me.qiooip.lazarus.modules.dynamic.api.DynamicItems;
import me.qiooip.lazarus.modules.dynamic.api.DynamicMessages;
import me.qiooip.lazarus.modules.dynamic.api.DynamicProfiles;
import me.qiooip.lazarus.modules.dynamic.api.DynamicRandom;
import me.qiooip.lazarus.modules.dynamic.api.DynamicRuntime;
import me.qiooip.lazarus.modules.dynamic.api.DynamicScheduler;
import me.qiooip.lazarus.modules.dynamic.api.DynamicServer;
import me.qiooip.lazarus.modules.dynamic.api.DynamicSettings;
import me.qiooip.lazarus.modules.dynamic.api.DynamicTimers;
import me.qiooip.lazarus.modules.dynamic.api.DynamicTransfer;
import me.qiooip.lazarus.modules.dynamic.bukkit.DynamicService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class DynamicModule implements Module {

    private final DynamicService service;

    public DynamicModule(
        DynamicSettings settings,
        DynamicMessages messages,
        DynamicClaims claims,
        DynamicRuntime runtime,
        DynamicItems items,
        DynamicScheduler scheduler,
        DynamicProfiles profiles,
        DynamicTimers timers,
        DynamicRandom random,
        DynamicTransfer transfer,
        DynamicServer server,
        DynamicBroadcasts broadcasts,
        DynamicColors colors,
        DynamicChat chat,
        DynamicEvents events,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new DynamicService(settings, messages, claims, runtime, items, scheduler,
            profiles, timers, random, transfer, server, broadcasts, colors, chat, events,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "dynamic";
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
