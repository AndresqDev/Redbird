package me.qiooip.lazarus.modules.pvp.support;

import me.qiooip.lazarus.modules.pvp.PvpModule;
import me.qiooip.lazarus.modules.pvp.abilities.AbilitiesService;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.classes.PvpClassManagerService;
import me.qiooip.lazarus.modules.pvp.pvp.PvpService;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

public final class PvpTestFixture {

    public final PvpFakes.Settings settings;
    public final PvpFakes.ConfigFiles config;
    public final PvpFakes.Messages messages;
    public final PvpFakes.Timers timers;
    public final PvpFakes.Claims claims;
    public final PvpFakes.Factions factions;
    public final PvpFakes.Nms nms;
    public final PvpFakes.Scheduler scheduler;
    public final PvpFakes.Metadata metadata;
    public final PvpFakes.Items items;
    public final PvpFakes.Players players;
    public final PvpFakes.Server server;
    public final PvpFakes.Sotw sotw;
    public final PvpFakes.Staff staff;
    public final PvpFakes.Scoreboards scoreboards;
    public final PvpFakes.LoggerBait loggerBait;
    public final PvpFakes.Events events;
    public final PvpFakes.Clock clock;
    public final PvpFakes.Random random;
    public final PvpPorts ports;
    public final PvpFakes.ListenerRegistry listeners;
    public final PvpFakes.CommandRegistry commands;
    public final PvpModule module;
    public final PvpService service;
    public final PvpClassManagerService classes;
    public final AbilitiesService abilities;

    public PvpTestFixture() {
        this(null);
    }

    public PvpTestFixture(Consumer<PvpTestFixture> customizer) {
        PvpTestPotionTypes.install();
        this.settings = new PvpFakes.Settings();
        this.config = new PvpFakes.ConfigFiles();
        this.messages = new PvpFakes.Messages();
        this.timers = new PvpFakes.Timers();
        this.claims = new PvpFakes.Claims();
        this.factions = new PvpFakes.Factions();
        this.nms = new PvpFakes.Nms();
        this.scheduler = new PvpFakes.Scheduler();
        this.metadata = new PvpFakes.Metadata();
        this.items = new PvpFakes.Items();
        this.players = new PvpFakes.Players();
        this.server = new PvpFakes.Server();
        this.sotw = new PvpFakes.Sotw();
        this.staff = new PvpFakes.Staff();
        this.scoreboards = new PvpFakes.Scoreboards();
        this.loggerBait = new PvpFakes.LoggerBait();
        this.events = new PvpFakes.Events();
        this.clock = new PvpFakes.Clock();
        this.random = new PvpFakes.Random();

        if(customizer != null) {
            customizer.accept(this);
        }

        this.ports = new PvpPorts(this.settings, this.config, this.messages, this.timers,
            this.claims, this.factions, this.nms, this.scheduler, this.metadata, this.items,
            this.players, this.server, this.sotw, this.staff, this.scoreboards, this.loggerBait,
            this.events, this.clock, this.random);
        this.listeners = new PvpFakes.ListenerRegistry();
        this.commands = new PvpFakes.CommandRegistry();
        this.module = new PvpModule(this.settings, this.config, this.messages, this.timers,
            this.claims, this.factions, this.nms, this.scheduler, this.metadata, this.items,
            this.players, this.server, this.sotw, this.staff, this.scoreboards, this.loggerBait,
            this.events, this.clock, this.random, this.listeners, this.commands);
        this.service = this.module.service();
        this.classes = this.service.classes();
        this.abilities = this.service.abilities();
    }

    public Player player(String name) {
        return PvpTestSupport.player(this.players, name);
    }

    public void start() {
        this.module.start();
    }

    public void stop() {
        this.module.stop();
    }
}
