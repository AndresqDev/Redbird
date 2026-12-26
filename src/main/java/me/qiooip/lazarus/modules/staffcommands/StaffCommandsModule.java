package me.qiooip.lazarus.modules.staffcommands;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.staffcommands.api.StaffBroadcasts;
import me.qiooip.lazarus.modules.staffcommands.api.StaffClock;
import me.qiooip.lazarus.modules.staffcommands.api.StaffCustomTimers;
import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMemory;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimers;
import me.qiooip.lazarus.modules.staffcommands.api.StaffReset;
import me.qiooip.lazarus.modules.staffcommands.api.StaffSaleTimers;
import me.qiooip.lazarus.modules.staffcommands.api.StaffScheduler;
import me.qiooip.lazarus.modules.staffcommands.api.StaffScoreboards;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffUserdata;
import me.qiooip.lazarus.modules.staffcommands.api.StaffWorld;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.CopyInventoryCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.CustomTimerCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.ExitCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.HardResetCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.LagCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.LastDeathsCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.LastKillsCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.PlaytimeCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SaleCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetExitCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetReclaimCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetSlotsCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetSpawnCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.StaffScoreboardCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.TimerCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.ViewDistanceCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

public final class StaffCommandsModule implements Module {

    private final StaffMessages messages;
    private final StaffFormatting formatting;
    private final StaffServer server;
    private final StaffClock clock;
    private final StaffMemory memory;
    private final StaffWorld world;
    private final StaffUserdata userdata;
    private final StaffReset reset;
    private final StaffCustomTimers customTimers;
    private final StaffSaleTimers saleTimers;
    private final StaffPlayerTimers playerTimers;
    private final StaffScoreboards scoreboards;
    private final StaffBroadcasts broadcasts;
    private final StaffScheduler scheduler;
    private final CommandRegistrar commandRegistrar;

    public StaffCommandsModule(
        StaffMessages messages,
        StaffFormatting formatting,
        StaffServer server,
        StaffClock clock,
        StaffMemory memory,
        StaffWorld world,
        StaffUserdata userdata,
        StaffReset reset,
        StaffCustomTimers customTimers,
        StaffSaleTimers saleTimers,
        StaffPlayerTimers playerTimers,
        StaffScoreboards scoreboards,
        StaffBroadcasts broadcasts,
        StaffScheduler scheduler,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.server = Objects.requireNonNull(server, "server");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.memory = Objects.requireNonNull(memory, "memory");
        this.world = Objects.requireNonNull(world, "world");
        this.userdata = Objects.requireNonNull(userdata, "userdata");
        this.reset = Objects.requireNonNull(reset, "reset");
        this.customTimers = Objects.requireNonNull(customTimers, "customTimers");
        this.saleTimers = Objects.requireNonNull(saleTimers, "saleTimers");
        this.playerTimers = Objects.requireNonNull(playerTimers, "playerTimers");
        this.scoreboards = Objects.requireNonNull(scoreboards, "scoreboards");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
    }

    @Override
    public String name() {
        return "staffcommands";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("copyinv", Collections.singletonList("cpi"),
            new CopyInventoryCommandHandler(this.messages, this.server));
        this.commandRegistrar.register("customtimer", Collections.emptyList(),
            new CustomTimerCommandHandler(this.messages, this.customTimers, this.formatting));
        this.commandRegistrar.register("exit", Collections.emptyList(),
            new ExitCommandHandler(this.messages, this.formatting, this.world));
        this.commandRegistrar.register("hardreset", Collections.emptyList(),
            new HardResetCommandHandler(this.messages, this.reset, this.userdata));
        this.commandRegistrar.register("lag", Arrays.asList("memory", "mem"),
            new LagCommandHandler(this.messages, this.server, this.clock, this.memory, this.formatting));
        this.commandRegistrar.register("lastdeaths", Collections.emptyList(),
            new LastDeathsCommandHandler(this.messages, this.server, this.userdata, this.formatting));
        this.commandRegistrar.register("lastkills", Collections.emptyList(),
            new LastKillsCommandHandler(this.messages, this.server, this.userdata, this.formatting));
        this.commandRegistrar.register("playtime", Collections.emptyList(),
            new PlaytimeCommandHandler(this.messages, this.server, this.formatting));
        this.commandRegistrar.register("sale", Collections.emptyList(),
            new SaleCommandHandler(this.messages, this.saleTimers, this.formatting, this.broadcasts));
        this.commandRegistrar.register("setexit", Collections.emptyList(),
            new SetExitCommandHandler(this.messages, this.formatting, this.world));
        this.commandRegistrar.register("setreclaim", Collections.emptyList(),
            new SetReclaimCommandHandler(this.messages, this.server, this.formatting, this.userdata));
        this.commandRegistrar.register("setslots", Collections.singletonList("slots"),
            new SetSlotsCommandHandler(this.messages, this.formatting, this.server, this.broadcasts));
        this.commandRegistrar.register("setspawn", Collections.emptyList(),
            new SetSpawnCommandHandler(this.messages, this.formatting, this.world));
        this.commandRegistrar.register("staffscoreboard", Collections.singletonList("staffsb"),
            new StaffScoreboardCommandHandler(this.messages, this.scoreboards));
        this.commandRegistrar.register("timer", Collections.emptyList(),
            new TimerCommandHandler(this.messages, this.server, this.formatting, this.playerTimers));
        this.commandRegistrar.register("viewdistance", Collections.singletonList("vd"),
            new ViewDistanceCommandHandler(this.messages, this.server, this.scheduler, this.formatting));
    }

    @Override
    public void stop() {
    }
}
