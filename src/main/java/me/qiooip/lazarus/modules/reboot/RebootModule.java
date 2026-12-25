package me.qiooip.lazarus.modules.reboot;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.reboot.api.RebootApi;
import me.qiooip.lazarus.modules.reboot.api.RebootBroadcasts;
import me.qiooip.lazarus.modules.reboot.api.RebootMessages;
import me.qiooip.lazarus.modules.reboot.api.RebootScheduler;
import me.qiooip.lazarus.modules.reboot.api.RebootServer;
import me.qiooip.lazarus.modules.reboot.api.RebootTime;
import me.qiooip.lazarus.modules.reboot.bukkit.RebootService;
import me.qiooip.lazarus.modules.reboot.bukkit.command.RebootCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

import java.util.Collections;
import java.util.Objects;

public final class RebootModule implements Module, RebootApi {

    private final RebootService service;
    private final RebootMessages messages;
    private final RebootTime time;
    private final CommandRegistrar commandRegistrar;

    public RebootModule(
        RebootMessages messages,
        RebootTime time,
        RebootBroadcasts broadcasts,
        RebootScheduler scheduler,
        RebootServer server,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.time = Objects.requireNonNull(time, "time");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new RebootService(messages, time, broadcasts, scheduler, server);
    }

    @Override
    public String name() {
        return "reboot";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("reboot", Collections.emptyList(),
            new RebootCommandHandler(this, this.messages, this.time));
    }

    @Override
    public void stop() {
    }

    @Override
    public boolean isRebooting() {
        return this.service.isRebooting();
    }

    @Override
    public void startReboot(int time) {
        this.service.startReboot(time);
    }

    @Override
    public void cancelReboot() {
        this.service.cancelReboot();
    }

    @Override
    public String getScoreboardEntry() {
        return this.service.getScoreboardEntry();
    }
}
