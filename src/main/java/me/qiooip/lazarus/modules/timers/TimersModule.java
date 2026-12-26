package me.qiooip.lazarus.modules.timers;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersClaims;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutorFactory;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersGames;
import me.qiooip.lazarus.modules.timers.api.TimersGlass;
import me.qiooip.lazarus.modules.timers.api.TimersLog;
import me.qiooip.lazarus.modules.timers.api.TimersLogout;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersScheduler;
import me.qiooip.lazarus.modules.timers.api.TimersScoreboard;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTeleport;

import java.util.Objects;

public final class TimersModule implements Module {

    private final TimersService service;

    public TimersModule(
        TimersSettings settings,
        TimersMessages messages,
        TimersPersistence persistence,
        TimersExecutorFactory executorFactory,
        TimersScheduler scheduler,
        TimersEvents events,
        TimersPlayers players,
        TimersFactions factions,
        TimersClaims claims,
        TimersGlass glass,
        TimersTeleport teleport,
        TimersScoreboard scoreboard,
        TimersGames games,
        TimersLogout logout,
        TimersBroadcasts broadcasts,
        TimersFormatting formatting,
        TimersLog log
    ) {
        this.service = new TimersService(
            Objects.requireNonNull(settings, "settings"),
            Objects.requireNonNull(messages, "messages"),
            Objects.requireNonNull(persistence, "persistence"),
            Objects.requireNonNull(executorFactory, "executorFactory"),
            Objects.requireNonNull(scheduler, "scheduler"),
            Objects.requireNonNull(events, "events"),
            Objects.requireNonNull(players, "players"),
            Objects.requireNonNull(factions, "factions"),
            Objects.requireNonNull(claims, "claims"),
            Objects.requireNonNull(glass, "glass"),
            Objects.requireNonNull(teleport, "teleport"),
            Objects.requireNonNull(scoreboard, "scoreboard"),
            Objects.requireNonNull(games, "games"),
            Objects.requireNonNull(logout, "logout"),
            Objects.requireNonNull(broadcasts, "broadcasts"),
            Objects.requireNonNull(formatting, "formatting"),
            Objects.requireNonNull(log, "log"));
    }

    @Override
    public String name() {
        return "timers";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    public TimersService service() {
        return this.service;
    }
}
