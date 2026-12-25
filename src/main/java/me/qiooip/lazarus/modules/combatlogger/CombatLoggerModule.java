package me.qiooip.lazarus.modules.combatlogger;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerApi;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerEvents;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerMetadata;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerProtections;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggers;
import me.qiooip.lazarus.modules.combatlogger.bukkit.CombatLoggerService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.UUID;

public final class CombatLoggerModule implements Module, CombatLoggerApi {

    private final CombatLoggerService service;

    public CombatLoggerModule(
        CombatLoggers loggers,
        CombatLoggerEvents events,
        CombatLoggerProtections protections,
        CombatLoggerMetadata metadata,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new CombatLoggerService(loggers, events, protections, metadata,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "combatlogger";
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
    public CombatLoggerHandle removeCombatLogger(UUID uuid) {
        return this.service.removeCombatLogger(uuid);
    }

    @Override
    public void setKickAll(boolean kickAll) {
        this.service.setKickAll(kickAll);
    }
}
