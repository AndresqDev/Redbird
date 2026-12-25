package me.qiooip.lazarus.modules.stats;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.stats.api.StatsApi;
import me.qiooip.lazarus.modules.stats.api.StatsInventories;
import me.qiooip.lazarus.modules.stats.api.StatsItems;
import me.qiooip.lazarus.modules.stats.api.StatsMessages;
import me.qiooip.lazarus.modules.stats.api.StatsSettings;
import me.qiooip.lazarus.modules.stats.api.StatsStatistics;
import me.qiooip.lazarus.modules.stats.bukkit.StatsService;
import me.qiooip.lazarus.modules.stats.bukkit.command.StatsCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class StatsModule implements Module, StatsApi {

    private final StatsService service;
    private final StatsMessages messages;
    private final CommandRegistrar commandRegistrar;

    public StatsModule(
        StatsSettings settings,
        StatsMessages messages,
        StatsItems items,
        StatsInventories inventories,
        StatsStatistics statistics,
        ProfilesApi userdata,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new StatsService(settings, items, inventories, statistics, userdata, listenerRegistrar);
    }

    @Override
    public String name() {
        return "stats";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("stats", Collections.singletonList("ores"),
            new StatsCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void openStatsInventory(Player sender, Player player) {
        this.service.openStatsInventory(sender, player);
    }
}
