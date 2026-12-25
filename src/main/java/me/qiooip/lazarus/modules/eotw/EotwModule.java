package me.qiooip.lazarus.modules.eotw;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.eotw.api.EotwBroadcasts;
import me.qiooip.lazarus.modules.eotw.api.EotwDeathbans;
import me.qiooip.lazarus.modules.eotw.api.EotwEvents;
import me.qiooip.lazarus.modules.eotw.api.EotwFactions;
import me.qiooip.lazarus.modules.eotw.api.EotwKoths;
import me.qiooip.lazarus.modules.eotw.api.EotwMessages;
import me.qiooip.lazarus.modules.eotw.api.EotwPlayers;
import me.qiooip.lazarus.modules.eotw.api.EotwScheduler;
import me.qiooip.lazarus.modules.eotw.api.EotwSettings;
import me.qiooip.lazarus.modules.eotw.api.EotwTime;
import me.qiooip.lazarus.modules.eotw.api.EotwTimers;
import me.qiooip.lazarus.modules.eotw.bukkit.EotwService;
import me.qiooip.lazarus.modules.eotw.bukkit.command.EotwCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.Objects;

public final class EotwModule implements Module, EotwApi {

    private final EotwService service;
    private final EotwMessages messages;
    private final EotwTime time;
    private final CommandRegistrar commandRegistrar;

    public EotwModule(
        EotwSettings settings,
        EotwKoths koths,
        EotwFactions factions,
        EotwDeathbans deathbans,
        EotwBroadcasts broadcasts,
        EotwTimers timers,
        EotwPlayers players,
        EotwScheduler scheduler,
        EotwEvents events,
        EotwMessages messages,
        EotwTime time,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.time = Objects.requireNonNull(time, "time");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new EotwService(settings, koths, factions, deathbans, broadcasts,
            timers, players, scheduler, events, messages);
    }

    @Override
    public String name() {
        return "eotw";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("eotw", Collections.emptyList(),
            new EotwCommandHandler(this, this.messages, this.time));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public boolean isActive() {
        return this.service.isActive();
    }

    @Override
    public void startPreEotwTask(CommandSender sender, int delay) {
        this.service.startPreEotwTask(sender, delay);
    }

    @Override
    public void startEotw(int delay) {
        this.service.startEotw(delay);
    }

    @Override
    public void stopEotw(CommandSender sender) {
        this.service.stopEotw(sender);
    }
}
