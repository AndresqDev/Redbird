package me.qiooip.lazarus.modules.pvpprot;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtAttackers;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaims;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClock;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEotw;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEvents;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtItems;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtMessages;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtScheduler;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtSettings;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTags;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTimers;
import me.qiooip.lazarus.modules.pvpprot.bukkit.PvpProtService;
import me.qiooip.lazarus.modules.pvpprot.bukkit.command.PvpProtCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.Collections;
import java.util.Objects;

public final class PvpProtModule implements Module {

    private final PvpProtService service;
    private final PvpProtTimers timers;
    private final PvpProtMessages messages;
    private final CommandRegistrar commandRegistrar;

    public PvpProtModule(
        PvpProtSettings settings,
        PvpProtTimers timers,
        PvpProtAttackers attackers,
        PvpProtItems items,
        PvpProtMessages messages,
        PvpProtClaims claims,
        PvpProtEvents events,
        PvpProtScheduler scheduler,
        PvpProtClock clock,
        PvpProtEotw eotw,
        PvpProtTags tags,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.timers = Objects.requireNonNull(timers, "timers");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new PvpProtService(settings, timers, attackers, items, messages,
            claims, events, scheduler, clock, eotw, tags, listenerRegistrar);
    }

    @Override
    public String name() {
        return "pvpprot";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("pvp", Collections.emptyList(),
            new PvpProtCommandHandler(this.timers, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
