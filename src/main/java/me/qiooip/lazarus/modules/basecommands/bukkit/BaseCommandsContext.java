package me.qiooip.lazarus.modules.basecommands.bukkit;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsAsync;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsBroadcasts;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsClock;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsCombatLoggers;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsEvents;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsItems;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsMessages;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsNms;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsProfiles;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsServer;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsSettings;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsText;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsTimers;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsVitals;

import java.util.Objects;

public final class BaseCommandsContext {

    private final BaseCommandsSettings settings;
    private final BaseCommandsMessages messages;
    private final BaseCommandsServer server;
    private final BaseCommandsItems items;
    private final BaseCommandsNms nms;
    private final BaseCommandsProfiles profiles;
    private final BaseCommandsTimers timers;
    private final BaseCommandsCombatLoggers combatLoggers;
    private final BaseCommandsEvents events;
    private final BaseCommandsBroadcasts broadcasts;
    private final BaseCommandsAsync async;
    private final BaseCommandsText text;
    private final BaseCommandsClock clock;
    private final BaseCommandsVitals vitals;

    public BaseCommandsContext(
        BaseCommandsSettings settings,
        BaseCommandsMessages messages,
        BaseCommandsServer server,
        BaseCommandsItems items,
        BaseCommandsNms nms,
        BaseCommandsProfiles profiles,
        BaseCommandsTimers timers,
        BaseCommandsCombatLoggers combatLoggers,
        BaseCommandsEvents events,
        BaseCommandsBroadcasts broadcasts,
        BaseCommandsAsync async,
        BaseCommandsText text,
        BaseCommandsClock clock,
        BaseCommandsVitals vitals
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.items = Objects.requireNonNull(items, "items");
        this.nms = Objects.requireNonNull(nms, "nms");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.combatLoggers = Objects.requireNonNull(combatLoggers, "combatLoggers");
        this.events = Objects.requireNonNull(events, "events");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.async = Objects.requireNonNull(async, "async");
        this.text = Objects.requireNonNull(text, "text");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.vitals = Objects.requireNonNull(vitals, "vitals");
    }

    public BaseCommandsSettings settings() {
        return this.settings;
    }

    public BaseCommandsMessages messages() {
        return this.messages;
    }

    public BaseCommandsServer server() {
        return this.server;
    }

    public BaseCommandsItems items() {
        return this.items;
    }

    public BaseCommandsNms nms() {
        return this.nms;
    }

    public BaseCommandsProfiles profiles() {
        return this.profiles;
    }

    public BaseCommandsTimers timers() {
        return this.timers;
    }

    public BaseCommandsCombatLoggers combatLoggers() {
        return this.combatLoggers;
    }

    public BaseCommandsEvents events() {
        return this.events;
    }

    public BaseCommandsBroadcasts broadcasts() {
        return this.broadcasts;
    }

    public BaseCommandsAsync async() {
        return this.async;
    }

    public BaseCommandsText text() {
        return this.text;
    }

    public BaseCommandsClock clock() {
        return this.clock;
    }

    public BaseCommandsVitals vitals() {
        return this.vitals;
    }
}
