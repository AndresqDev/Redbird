package me.qiooip.lazarus.modules.goldenapple;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleFormatter;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessages;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleServer;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleSettings;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleTimers;
import me.qiooip.lazarus.modules.goldenapple.bukkit.GoldenAppleService;
import me.qiooip.lazarus.modules.goldenapple.bukkit.command.GoldenAppleCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.Collections;
import java.util.Objects;

public final class GoldenAppleModule implements Module {

    private final GoldenAppleService service;
    private final GoldenAppleMessages messages;
    private final GoldenAppleTimers timers;
    private final GoldenAppleServer server;
    private final CommandRegistrar commandRegistrar;

    public GoldenAppleModule(
        GoldenAppleSettings settings,
        GoldenAppleMessages messages,
        GoldenAppleFormatter formatter,
        GoldenAppleTimers timers,
        GoldenAppleServer server,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new GoldenAppleService(settings, messages, formatter, timers, listenerRegistrar);
    }

    @Override
    public String name() {
        return "goldenapple";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("goldenapple", Collections.singletonList("gapple"),
            new GoldenAppleCommandHandler(this.messages, this.timers, this.server));
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
