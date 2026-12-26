package me.qiooip.lazarus.modules.sotw;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.sotw.api.SotwAttackers;
import me.qiooip.lazarus.modules.sotw.api.SotwBroadcasts;
import me.qiooip.lazarus.modules.sotw.api.SotwClaims;
import me.qiooip.lazarus.modules.sotw.api.SotwItems;
import me.qiooip.lazarus.modules.sotw.api.SotwMessages;
import me.qiooip.lazarus.modules.sotw.api.SotwPlayers;
import me.qiooip.lazarus.modules.sotw.api.SotwScheduler;
import me.qiooip.lazarus.modules.sotw.api.SotwScoreboard;
import me.qiooip.lazarus.modules.sotw.api.SotwSettings;
import me.qiooip.lazarus.modules.sotw.api.SotwSpawns;
import me.qiooip.lazarus.modules.sotw.api.SotwTime;
import me.qiooip.lazarus.modules.sotw.api.SotwTimers;
import me.qiooip.lazarus.modules.sotw.bukkit.SotwService;
import me.qiooip.lazarus.modules.sotw.bukkit.command.SotwCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class SotwModule implements Module, SotwApi {

    private final SotwService service;
    private final SotwTimers timers;
    private final SotwSettings settings;
    private final SotwScheduler scheduler;
    private final SotwMessages messages;
    private final SotwTime time;
    private final CommandRegistrar commandRegistrar;

    public SotwModule(
        SotwSettings settings,
        SotwTimers timers,
        SotwTime time,
        SotwClaims claims,
        SotwPlayers players,
        SotwScoreboard scoreboard,
        SotwBroadcasts broadcasts,
        SotwScheduler scheduler,
        SotwItems items,
        SotwSpawns spawns,
        SotwAttackers attackers,
        SotwMessages messages,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.timers = Objects.requireNonNull(timers, "timers");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.time = Objects.requireNonNull(time, "time");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new SotwService(settings, timers, time, claims, players, scoreboard,
            broadcasts, scheduler, items, spawns, attackers, messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "sotw";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("sotw", Collections.emptyList(),
            new SotwCommandHandler(this, this.timers, this.settings, this.scheduler,
                this.messages, this.time));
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
    public boolean isPlayerSotwEnabled(Player player) {
        return this.service.isPlayerSotwEnabled(player);
    }

    @Override
    public boolean isUnderSotwProtection(Player player) {
        return this.service.isUnderSotwProtection(player);
    }

    @Override
    public void startSotwTimer(CommandSender sender, int time) {
        this.service.startSotwTimer(sender, time);
    }

    @Override
    public void stopSotwTimer(CommandSender sender) {
        this.service.stopSotwTimer(sender);
    }

    @Override
    public void enableSotwForPlayer(Player player) {
        this.service.enableSotwForPlayer(player);
    }

    @Override
    public void showSotwInvisiblePlayers() {
        this.service.showSotwInvisiblePlayers();
    }

    @Override
    public void toggleSotwInvisibility(CommandSender sender, Boolean hide) {
        this.service.toggleSotwInvisibility(sender, hide);
    }
}
