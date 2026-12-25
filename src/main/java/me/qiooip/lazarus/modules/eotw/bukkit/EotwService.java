package me.qiooip.lazarus.modules.eotw.bukkit;

import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.eotw.api.EotwBroadcasts;
import me.qiooip.lazarus.modules.eotw.api.EotwDeathbans;
import me.qiooip.lazarus.modules.eotw.api.EotwEvents;
import me.qiooip.lazarus.modules.eotw.api.EotwFactions;
import me.qiooip.lazarus.modules.eotw.api.EotwKoth;
import me.qiooip.lazarus.modules.eotw.api.EotwKoths;
import me.qiooip.lazarus.modules.eotw.api.EotwMessages;
import me.qiooip.lazarus.modules.eotw.api.EotwPlayers;
import me.qiooip.lazarus.modules.eotw.api.EotwScheduler;
import me.qiooip.lazarus.modules.eotw.api.EotwSettings;
import me.qiooip.lazarus.modules.eotw.api.EotwTimers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class EotwService implements EotwApi {

    private final EotwSettings settings;
    private final EotwKoths koths;
    private final EotwFactions factions;
    private final EotwDeathbans deathbans;
    private final EotwBroadcasts broadcasts;
    private final EotwTimers timers;
    private final EotwPlayers players;
    private final EotwScheduler scheduler;
    private final EotwEvents events;
    private final EotwMessages messages;
    private boolean running;
    private boolean started;

    public EotwService(
        EotwSettings settings,
        EotwKoths koths,
        EotwFactions factions,
        EotwDeathbans deathbans,
        EotwBroadcasts broadcasts,
        EotwTimers timers,
        EotwPlayers players,
        EotwScheduler scheduler,
        EotwEvents events,
        EotwMessages messages
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.koths = Objects.requireNonNull(koths, "koths");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.deathbans = Objects.requireNonNull(deathbans, "deathbans");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.players = Objects.requireNonNull(players, "players");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.events = Objects.requireNonNull(events, "events");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    public void start() {
        if(this.started) return;

        this.events.bind(this::handlePlayerFactionCreate);
        this.started = true;
    }

    public void stop() {
        if(!this.started) return;

        this.events.unbind();
        this.started = false;
    }

    private boolean isPreTaskOrActive() {
        return this.running || this.timers.isEotwTimerActive();
    }

    @Override
    public boolean isActive() {
        return this.running;
    }

    @Override
    public void startPreEotwTask(CommandSender sender, int delay) {
        if(this.isPreTaskOrActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.alreadyRunning());
            return;
        }

        EotwKoth koth = this.koths.findKoth("EOTW");

        if(koth == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.noEotwKoth());
            return;
        }

        this.timers.activateEotwTimer(sender, delay);
        this.broadcasts.sendMessage(this.messages.timerStarted(delay));
    }

    @Override
    public void startEotw(int delay) {
        EotwKoth koth = this.koths.findKoth("EOTW");

        if(koth == null) {
            this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.noEotwKoth());
            return;
        }

        this.running = true;
        koth.start();
        this.factions.setAllRaidable(true);
        this.factions.setSpawnFactionState(false, true);

        for(Player player : this.players.onlinePlayers()) {
            if(!this.timers.isPvpProtectionActive(player)) continue;

            this.timers.cancelPvpProtection(player);
            player.sendMessage(this.messages.prefix() + this.messages.pvpTimerDisabled());
        }

        if(this.settings.clearDeathbansOnStart()) {
            this.deathbans.clearDeathbans();
        }

        this.timers.cancelDtrRegen();
        this.broadcasts.sendMessage(this.messages.broadcastStart());
    }

    @Override
    public void stopEotw(CommandSender sender) {
        if(!this.isPreTaskOrActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.notRunning());
            return;
        }

        this.running = false;
        this.koths.stopRunningKoth("EOTW");
        this.factions.setSpawnFactionState(true, false);
        this.factions.setAllRaidable(false);
        this.timers.cancelEotwTimer();
        this.timers.startDtrRegen();
        this.broadcasts.sendMessage(this.messages.broadcastStop());
    }

    private void handlePlayerFactionCreate(String factionName) {
        if(!this.running) return;

        this.scheduler.runSync(() -> this.factions.resetPlayerFactionDtr(
            factionName, this.settings.factionMinDtr()));
    }
}
