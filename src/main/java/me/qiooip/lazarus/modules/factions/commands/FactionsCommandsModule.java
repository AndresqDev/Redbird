package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.core.Module;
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
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

import java.util.Arrays;
import java.util.Objects;

public final class FactionsCommandsModule implements Module {

    private final FactionsCommandContext context;
    private final CommandRegistrar commandRegistrar;
    private FactionsCommandHandler handler;
    private boolean started;

    public FactionsCommandsModule(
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
        FactionsCommandsLog log,
        CommandRegistrar commandRegistrar
    ) {
        this.context = new FactionsCommandContext(api, settings, messages, formatting, server, async, claims,
            selections, timers, economy, profiles, deathban, leaderboards, koth, tab, vanish, eotw, log);
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
    }

    @Override
    public String name() {
        return "factionscommands";
    }

    @Override
    public void start() {
        if(this.started) return;

        this.handler = new FactionsCommandHandler(this.context);
        this.commandRegistrar.register("faction", Arrays.asList("f", "factions", "t", "team", "teams"),
            this.handler);
        this.started = true;
    }

    @Override
    public void stop() {
        if(!this.started) return;

        this.handler.disable();
        this.started = false;
    }
}
