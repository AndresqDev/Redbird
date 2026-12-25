package me.qiooip.lazarus.modules.combattag;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.combattag.api.CombatTagApi;
import me.qiooip.lazarus.modules.combattag.api.CombatTagAttackers;
import me.qiooip.lazarus.modules.combattag.api.CombatTagClock;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessages;
import me.qiooip.lazarus.modules.combattag.api.CombatTagSettings;
import me.qiooip.lazarus.modules.combattag.api.CombatTagTimers;
import me.qiooip.lazarus.modules.combattag.bukkit.CombatTagService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class CombatTagModule implements Module, CombatTagApi {

    private final CombatTagService service;

    public CombatTagModule(
        CombatTagSettings settings,
        CombatTagTimers timers,
        CombatTagAttackers attackers,
        CombatTagClock clock,
        CombatTagMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new CombatTagService(settings, timers, attackers, clock, messages,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "combattag";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void clear() {
        this.service.clear();
    }
}
