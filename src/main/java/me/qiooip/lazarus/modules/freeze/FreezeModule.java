package me.qiooip.lazarus.modules.freeze;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.freeze.api.FreezeApi;
import me.qiooip.lazarus.modules.freeze.api.FreezeAttackers;
import me.qiooip.lazarus.modules.freeze.api.FreezeBroadcasts;
import me.qiooip.lazarus.modules.freeze.api.FreezeEffects;
import me.qiooip.lazarus.modules.freeze.api.FreezeEvents;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessages;
import me.qiooip.lazarus.modules.freeze.api.FreezeScheduler;
import me.qiooip.lazarus.modules.freeze.api.FreezeServer;
import me.qiooip.lazarus.modules.freeze.api.FreezeSettings;
import me.qiooip.lazarus.modules.freeze.bukkit.FreezeService;
import me.qiooip.lazarus.modules.freeze.bukkit.command.FreezeAllCommandHandler;
import me.qiooip.lazarus.modules.freeze.bukkit.command.FreezeCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class FreezeModule implements Module, FreezeApi {

    private final FreezeService service;
    private final FreezeMessages messages;
    private final FreezeServer server;
    private final CommandRegistrar commandRegistrar;

    public FreezeModule(
        FreezeSettings settings,
        FreezeMessages messages,
        FreezeEvents events,
        FreezeBroadcasts broadcasts,
        FreezeServer server,
        FreezeScheduler scheduler,
        FreezeEffects effects,
        FreezeAttackers attackers,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new FreezeService(settings, messages, events, broadcasts, server, scheduler, effects,
            attackers, listenerRegistrar);
    }

    @Override
    public String name() {
        return "freeze";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("freeze", Collections.singletonList("ss"),
            new FreezeCommandHandler(this, this.messages, this.server));
        this.commandRegistrar.register("freezeall", Collections.singletonList("ssall"),
            new FreezeAllCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void toggleFreeze(CommandSender sender, Player target) {
        this.service.toggleFreeze(sender, target);
    }

    @Override
    public void toggleFreezeAll(CommandSender sender) {
        this.service.toggleFreezeAll(sender);
    }

    @Override
    public boolean isFrozen(Player player) {
        return this.service.isFrozen(player);
    }
}
