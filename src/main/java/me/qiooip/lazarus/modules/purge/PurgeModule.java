package me.qiooip.lazarus.modules.purge;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.modules.purge.api.PurgeBroadcasts;
import me.qiooip.lazarus.modules.purge.api.PurgeDurationParser;
import me.qiooip.lazarus.modules.purge.api.PurgeFormatter;
import me.qiooip.lazarus.modules.purge.api.PurgeMessages;
import me.qiooip.lazarus.modules.purge.api.PurgeServer;
import me.qiooip.lazarus.modules.purge.api.PurgeTimers;
import me.qiooip.lazarus.modules.purge.bukkit.PurgeService;
import me.qiooip.lazarus.modules.purge.bukkit.command.PurgeCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.Objects;

public final class PurgeModule implements Module, PurgeApi {

    private final PurgeService service;
    private final PurgeMessages messages;
    private final PurgeDurationParser durationParser;
    private final PurgeServer server;
    private final CommandRegistrar commandRegistrar;

    public PurgeModule(
        PurgeMessages messages,
        PurgeFormatter formatter,
        PurgeTimers timers,
        PurgeBroadcasts broadcasts,
        PurgeDurationParser durationParser,
        PurgeServer server,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.durationParser = Objects.requireNonNull(durationParser, "durationParser");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new PurgeService(messages, formatter, timers, broadcasts);
    }

    @Override
    public String name() {
        return "purge";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("purge", Collections.emptyList(),
            new PurgeCommandHandler(this, this.messages, this.durationParser, this.server));
    }

    @Override
    public void stop() {
    }

    @Override
    public boolean isActive() {
        return this.service.isActive();
    }

    @Override
    public void startPrePurgeTask(CommandSender sender, int initialDelay, int purgeDuration) {
        this.service.startPrePurgeTask(sender, initialDelay, purgeDuration);
    }

    @Override
    public void startPurge(int delay) {
        this.service.startPurge(delay);
    }

    @Override
    public void stopPurge(CommandSender sender) {
        this.service.stopPurge(sender);
    }
}
