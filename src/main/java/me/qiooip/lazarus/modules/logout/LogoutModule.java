package me.qiooip.lazarus.modules.logout;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.logout.api.LogoutApi;
import me.qiooip.lazarus.modules.logout.api.LogoutMessages;
import me.qiooip.lazarus.modules.logout.api.LogoutServer;
import me.qiooip.lazarus.modules.logout.api.LogoutSettings;
import me.qiooip.lazarus.modules.logout.api.LogoutTimers;
import me.qiooip.lazarus.modules.logout.bukkit.LogoutService;
import me.qiooip.lazarus.modules.logout.bukkit.command.LogoutCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class LogoutModule implements Module, LogoutApi {

    private final LogoutService service;
    private final LogoutMessages messages;
    private final LogoutSettings settings;
    private final LogoutServer server;
    private final CommandRegistrar commandRegistrar;

    public LogoutModule(
        LogoutMessages messages,
        LogoutSettings settings,
        LogoutTimers timers,
        LogoutServer server,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new LogoutService(messages, timers, listenerRegistrar);
    }

    @Override
    public String name() {
        return "logout";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("logout", Collections.emptyList(),
            new LogoutCommandHandler(this, this.messages, this.settings, this.server));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public boolean isActive(Player player) {
        return this.service.isActive(player);
    }

    @Override
    public void activate(Player player) {
        this.service.activate(player);
    }

    @Override
    public void cancel(Player player) {
        this.service.cancel(player);
    }
}
