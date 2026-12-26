package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsAsync;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsClaims;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsDeathban;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEconomy;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEotw;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsFormatting;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsKoth;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLeaderboards;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLog;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsMessages;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsProfiles;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSelections;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsServer;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSettings;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTab;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTimers;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsVanish;

import java.util.Objects;

public final class FactionsCommandContext {

    private final FactionsApi api;
    private final FactionsCommandsSettings settings;
    private final FactionsCommandsMessages messages;
    private final FactionsCommandsFormatting formatting;
    private final FactionsCommandsServer server;
    private final FactionsCommandsAsync async;
    private final FactionsCommandsClaims claims;
    private final FactionsCommandsSelections selections;
    private final FactionsCommandsTimers timers;
    private final FactionsCommandsEconomy economy;
    private final FactionsCommandsProfiles profiles;
    private final FactionsCommandsDeathban deathban;
    private final FactionsCommandsLeaderboards leaderboards;
    private final FactionsCommandsKoth koth;
    private final FactionsCommandsTab tab;
    private final FactionsCommandsVanish vanish;
    private final FactionsCommandsEotw eotw;
    private final FactionsCommandsLog log;

    public FactionsCommandContext(
        FactionsApi api,
        FactionsCommandsSettings settings,
        FactionsCommandsMessages messages,
        FactionsCommandsFormatting formatting,
        FactionsCommandsServer server,
        FactionsCommandsAsync async,
        FactionsCommandsClaims claims,
        FactionsCommandsSelections selections,
        FactionsCommandsTimers timers,
        FactionsCommandsEconomy economy,
        FactionsCommandsProfiles profiles,
        FactionsCommandsDeathban deathban,
        FactionsCommandsLeaderboards leaderboards,
        FactionsCommandsKoth koth,
        FactionsCommandsTab tab,
        FactionsCommandsVanish vanish,
        FactionsCommandsEotw eotw,
        FactionsCommandsLog log
    ) {
        this.api = Objects.requireNonNull(api, "api");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.server = Objects.requireNonNull(server, "server");
        this.async = Objects.requireNonNull(async, "async");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.selections = Objects.requireNonNull(selections, "selections");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.economy = Objects.requireNonNull(economy, "economy");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.deathban = Objects.requireNonNull(deathban, "deathban");
        this.leaderboards = Objects.requireNonNull(leaderboards, "leaderboards");
        this.koth = Objects.requireNonNull(koth, "koth");
        this.tab = Objects.requireNonNull(tab, "tab");
        this.vanish = Objects.requireNonNull(vanish, "vanish");
        this.eotw = Objects.requireNonNull(eotw, "eotw");
        this.log = Objects.requireNonNull(log, "log");
    }

    public FactionsApi api() {
        return this.api;
    }

    public FactionsCommandsSettings settings() {
        return this.settings;
    }

    public FactionsCommandsMessages messages() {
        return this.messages;
    }

    public FactionsCommandsFormatting formatting() {
        return this.formatting;
    }

    public FactionsCommandsServer server() {
        return this.server;
    }

    public FactionsCommandsAsync async() {
        return this.async;
    }

    public FactionsCommandsClaims claims() {
        return this.claims;
    }

    public FactionsCommandsSelections selections() {
        return this.selections;
    }

    public FactionsCommandsTimers timers() {
        return this.timers;
    }

    public FactionsCommandsEconomy economy() {
        return this.economy;
    }

    public FactionsCommandsProfiles profiles() {
        return this.profiles;
    }

    public FactionsCommandsDeathban deathban() {
        return this.deathban;
    }

    public FactionsCommandsLeaderboards leaderboards() {
        return this.leaderboards;
    }

    public FactionsCommandsKoth koth() {
        return this.koth;
    }

    public FactionsCommandsTab tab() {
        return this.tab;
    }

    public FactionsCommandsVanish vanish() {
        return this.vanish;
    }

    public FactionsCommandsEotw eotw() {
        return this.eotw;
    }

    public FactionsCommandsLog log() {
        return this.log;
    }
}
