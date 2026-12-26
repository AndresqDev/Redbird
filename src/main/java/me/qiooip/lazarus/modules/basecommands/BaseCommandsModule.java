package me.qiooip.lazarus.modules.basecommands;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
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
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.BackCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.BroadcastCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.BroadcastRawCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.ClearInventoryCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.CraftCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.EnchantCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.EnderchestCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.ExperienceCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.FeedCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.FixedGamemodeCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.FlyCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.GamemodeCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.GiveCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.GodCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.HealCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.IgnoreCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.ItemCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.KickallCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.KillCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.KillallCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.MoreCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.PingCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.RenameCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.RepairCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.SeenCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.SpawnerCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.SpeedCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.TeleportAllCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.TeleportCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.TeleportHereCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.TeleportPositionCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.TimeCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.TopCommandHandler;
import me.qiooip.lazarus.modules.basecommands.bukkit.command.WorldCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.GameMode;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

public final class BaseCommandsModule implements Module {

    private final BaseCommandsContext context;
    private final CommandRegistrar commandRegistrar;

    public BaseCommandsModule(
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
        BaseCommandsVitals vitals,
        CommandRegistrar commandRegistrar
    ) {
        this.context = new BaseCommandsContext(settings, messages, server, items, nms, profiles,
            timers, combatLoggers, events, broadcasts, async, text, clock, vitals);
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
    }

    @Override
    public String name() {
        return "basecommands";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("adventure", Collections.singletonList("gma"),
            new FixedGamemodeCommandHandler(this.context, GameMode.ADVENTURE, "adventure"));
        this.commandRegistrar.register("back", Collections.emptyList(),
            new BackCommandHandler(this.context));
        this.commandRegistrar.register("broadcast", Collections.singletonList("bc"),
            new BroadcastCommandHandler(this.context));
        this.commandRegistrar.register("broadcastraw", Collections.singletonList("bcraw"),
            new BroadcastRawCommandHandler(this.context));
        this.commandRegistrar.register("clearinventory", Arrays.asList("ci", "clearinv"),
            new ClearInventoryCommandHandler(this.context));
        this.commandRegistrar.register("craft", Collections.singletonList("workbench"),
            new CraftCommandHandler(this.context));
        this.commandRegistrar.register("creative", Collections.singletonList("gmc"),
            new FixedGamemodeCommandHandler(this.context, GameMode.CREATIVE, "creative"));
        this.commandRegistrar.register("day", Collections.emptyList(),
            new TimeCommandHandler(this.context, "lazarus.day", 0L,
                BaseCommandMessage.TIME_MESSAGE_DAY));
        this.commandRegistrar.register("enchant", Collections.emptyList(),
            new EnchantCommandHandler(this.context));
        this.commandRegistrar.register("enderchest", Collections.singletonList("ec"),
            new EnderchestCommandHandler(this.context));
        this.commandRegistrar.register("experience", Arrays.asList("exp", "xp"),
            new ExperienceCommandHandler(this.context));
        this.commandRegistrar.register("feed", Collections.singletonList("eat"),
            new FeedCommandHandler(this.context));
        this.commandRegistrar.register("fly", Collections.emptyList(),
            new FlyCommandHandler(this.context));
        this.commandRegistrar.register("gamemode", Collections.singletonList("gm"),
            new GamemodeCommandHandler(this.context));
        this.commandRegistrar.register("give", Collections.emptyList(),
            new GiveCommandHandler(this.context));
        this.commandRegistrar.register("god", Collections.emptyList(),
            new GodCommandHandler(this.context));
        this.commandRegistrar.register("heal", Collections.emptyList(),
            new HealCommandHandler(this.context));
        this.commandRegistrar.register("ignore", Collections.emptyList(),
            new IgnoreCommandHandler(this.context));
        this.commandRegistrar.register("item", Collections.singletonList("i"),
            new ItemCommandHandler(this.context));
        this.commandRegistrar.register("kickall", Collections.emptyList(),
            new KickallCommandHandler(this.context));
        this.commandRegistrar.register("killall", Collections.emptyList(),
            new KillallCommandHandler(this.context));
        this.commandRegistrar.register("kill", Collections.emptyList(),
            new KillCommandHandler(this.context));
        this.commandRegistrar.register("more", Collections.emptyList(),
            new MoreCommandHandler(this.context));
        this.commandRegistrar.register("night", Collections.emptyList(),
            new TimeCommandHandler(this.context, "lazarus.night", 14400L,
                BaseCommandMessage.TIME_MESSAGE_NIGHT));
        this.commandRegistrar.register("ping", Collections.emptyList(),
            new PingCommandHandler(this.context));
        this.commandRegistrar.register("rename", Collections.emptyList(),
            new RenameCommandHandler(this.context));
        this.commandRegistrar.register("repair", Collections.singletonList("fix"),
            new RepairCommandHandler(this.context));
        this.commandRegistrar.register("seen", Collections.emptyList(),
            new SeenCommandHandler(this.context));
        this.commandRegistrar.register("spawner", Collections.emptyList(),
            new SpawnerCommandHandler(this.context));
        this.commandRegistrar.register("speed", Collections.emptyList(),
            new SpeedCommandHandler(this.context));
        this.commandRegistrar.register("survival", Collections.singletonList("gms"),
            new FixedGamemodeCommandHandler(this.context, GameMode.SURVIVAL, "survival"));
        this.commandRegistrar.register("teleportall", Collections.singletonList("tpall"),
            new TeleportAllCommandHandler(this.context));
        this.commandRegistrar.register("teleport", Collections.singletonList("tp"),
            new TeleportCommandHandler(this.context));
        this.commandRegistrar.register("teleporthere", Arrays.asList("tphere", "s"),
            new TeleportHereCommandHandler(this.context));
        this.commandRegistrar.register("teleportposition", Arrays.asList("teleportpos", "tppos"),
            new TeleportPositionCommandHandler(this.context));
        this.commandRegistrar.register("top", Collections.emptyList(),
            new TopCommandHandler(this.context));
        this.commandRegistrar.register("world", Collections.emptyList(),
            new WorldCommandHandler(this.context));
    }

    @Override
    public void stop() {
    }
}
