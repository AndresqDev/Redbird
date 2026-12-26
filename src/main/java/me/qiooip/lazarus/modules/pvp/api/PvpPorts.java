package me.qiooip.lazarus.modules.pvp.api;

import java.util.Objects;

public final class PvpPorts {

    private final PvpSettings settings;
    private final PvpConfigFiles config;
    private final PvpMessages messages;
    private final PvpTimers timers;
    private final PvpClaims claims;
    private final PvpFactions factions;
    private final PvpNms nms;
    private final PvpScheduler scheduler;
    private final PvpMetadata metadata;
    private final PvpItems items;
    private final PvpPlayers players;
    private final PvpServer server;
    private final PvpSotw sotw;
    private final PvpStaff staff;
    private final PvpScoreboards scoreboards;
    private final PvpLoggerBait loggerBait;
    private final PvpEvents events;
    private final PvpClock clock;
    private final PvpRandom random;

    public PvpPorts(PvpSettings settings, PvpConfigFiles config, PvpMessages messages,
                    PvpTimers timers, PvpClaims claims, PvpFactions factions, PvpNms nms,
                    PvpScheduler scheduler, PvpMetadata metadata, PvpItems items,
                    PvpPlayers players, PvpServer server, PvpSotw sotw, PvpStaff staff,
                    PvpScoreboards scoreboards, PvpLoggerBait loggerBait, PvpEvents events,
                    PvpClock clock, PvpRandom random) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.config = Objects.requireNonNull(config, "config");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.nms = Objects.requireNonNull(nms, "nms");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.metadata = Objects.requireNonNull(metadata, "metadata");
        this.items = Objects.requireNonNull(items, "items");
        this.players = Objects.requireNonNull(players, "players");
        this.server = Objects.requireNonNull(server, "server");
        this.sotw = Objects.requireNonNull(sotw, "sotw");
        this.staff = Objects.requireNonNull(staff, "staff");
        this.scoreboards = Objects.requireNonNull(scoreboards, "scoreboards");
        this.loggerBait = Objects.requireNonNull(loggerBait, "loggerBait");
        this.events = Objects.requireNonNull(events, "events");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.random = Objects.requireNonNull(random, "random");
    }

    public PvpSettings settings() { return this.settings; }
    public PvpConfigFiles config() { return this.config; }
    public PvpMessages messages() { return this.messages; }
    public PvpTimers timers() { return this.timers; }
    public PvpClaims claims() { return this.claims; }
    public PvpFactions factions() { return this.factions; }
    public PvpNms nms() { return this.nms; }
    public PvpScheduler scheduler() { return this.scheduler; }
    public PvpMetadata metadata() { return this.metadata; }
    public PvpItems items() { return this.items; }
    public PvpPlayers players() { return this.players; }
    public PvpServer server() { return this.server; }
    public PvpSotw sotw() { return this.sotw; }
    public PvpStaff staff() { return this.staff; }
    public PvpScoreboards scoreboards() { return this.scoreboards; }
    public PvpLoggerBait loggerBait() { return this.loggerBait; }
    public PvpEvents events() { return this.events; }
    public PvpClock clock() { return this.clock; }
    public PvpRandom random() { return this.random; }
}
