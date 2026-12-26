package me.qiooip.lazarus.modules.topcommands;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsBroadcasts;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsClock;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsPlugin;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsProfiles;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsVanish;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.CoordsCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.FocusCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.HelpCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.LazarusCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.ListCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.MinerEffectsCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.ReportCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.RequestCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.SpawnCreditsCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.TellLocationCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.UnfocusCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

public final class TopCommandsModule implements Module {

    private final TopCommandsMessages messages;
    private final TopCommandsConfig config;
    private final TopCommandsServer server;
    private final TopCommandsScheduler scheduler;
    private final TopCommandsClock clock;
    private final TopCommandsFormatter formatter;
    private final TopCommandsBroadcasts broadcasts;
    private final TopCommandsCooldowns cooldowns;
    private final TopCommandsFactions factions;
    private final TopCommandsVanish vanish;
    private final TopCommandsMinerEffects minerEffects;
    private final TopCommandsProfiles profiles;
    private final TopCommandsPlugin plugin;
    private final CommandRegistrar commandRegistrar;

    public TopCommandsModule(
        TopCommandsMessages messages,
        TopCommandsConfig config,
        TopCommandsServer server,
        TopCommandsScheduler scheduler,
        TopCommandsClock clock,
        TopCommandsFormatter formatter,
        TopCommandsBroadcasts broadcasts,
        TopCommandsCooldowns cooldowns,
        TopCommandsFactions factions,
        TopCommandsVanish vanish,
        TopCommandsMinerEffects minerEffects,
        TopCommandsProfiles profiles,
        TopCommandsPlugin plugin,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.config = Objects.requireNonNull(config, "config");
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.vanish = Objects.requireNonNull(vanish, "vanish");
        this.minerEffects = Objects.requireNonNull(minerEffects, "minerEffects");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
    }

    @Override
    public String name() {
        return "topcommands";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("coords", Collections.emptyList(),
            new CoordsCommandHandler(this.messages, this.scheduler));
        this.commandRegistrar.register("focus", Collections.emptyList(),
            new FocusCommandHandler(this.messages, this.scheduler, this.factions, this.server));
        this.commandRegistrar.register("help", Collections.singletonList("?"),
            new HelpCommandHandler(this.messages, this.scheduler));
        this.commandRegistrar.register("lazarus", Collections.emptyList(),
            new LazarusCommandHandler(this.messages, this.scheduler, this.plugin, this.clock));
        this.commandRegistrar.register("list", Collections.emptyList(),
            new ListCommandHandler(this.messages, this.scheduler, this.config, this.server,
                this.vanish));
        this.commandRegistrar.register("minereffects", Collections.singletonList("minereffect"),
            new MinerEffectsCommandHandler(this.messages, this.scheduler, this.minerEffects));
        this.commandRegistrar.register("report", Collections.emptyList(),
            new ReportCommandHandler(this.messages, this.scheduler, this.server, this.cooldowns,
                this.config, this.formatter, this.broadcasts));
        this.commandRegistrar.register("request", Collections.singletonList("helpop"),
            new RequestCommandHandler(this.messages, this.scheduler, this.cooldowns, this.config,
                this.formatter, this.broadcasts));
        this.commandRegistrar.register("spawncredits", Collections.emptyList(),
            new SpawnCreditsCommandHandler(this.messages, this.scheduler, this.server, this.profiles,
                this.formatter));
        this.commandRegistrar.register("telllocation", Arrays.asList("tellloc", "tl"),
            new TellLocationCommandHandler(this.messages, this.scheduler, this.factions, this.server,
                this.formatter));
        this.commandRegistrar.register("unfocus", Collections.emptyList(),
            new UnfocusCommandHandler(this.messages, this.scheduler, this.factions, this.server));
    }

    @Override
    public void stop() {
    }
}
