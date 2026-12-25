package me.qiooip.lazarus.modules.leaderboard;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEvents;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactions;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLog;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardRepository;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardSettings;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import me.qiooip.lazarus.modules.leaderboard.bukkit.LeaderboardService;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.LeaderboardCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopBalanceCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopDeathsCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopKillstreakCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopKillsCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.Objects;
import java.util.UUID;

public final class LeaderboardModule implements Module, LeaderboardApi {

    private final LeaderboardService service;
    private final LeaderboardSettings settings;
    private final LeaderboardMessages messages;
    private final CommandRegistrar commandRegistrar;

    public LeaderboardModule(
        LeaderboardRepository repository,
        LeaderboardSettings settings,
        LeaderboardMessages messages,
        LeaderboardEvents events,
        LeaderboardFactions factions,
        LeaderboardLog log,
        CommandRegistrar commandRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new LeaderboardService(repository, messages, events, factions, log);
    }

    @Override
    public String name() {
        return "leaderboard";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("leaderboard", Collections.singletonList("lb"),
            new LeaderboardCommandHandler(this, this.messages, this.settings));
        this.commandRegistrar.register("topbalance", Collections.emptyList(),
            new TopBalanceCommandHandler(this, this.messages));
        this.commandRegistrar.register("topdeaths", Collections.emptyList(),
            new TopDeathsCommandHandler(this, this.messages));
        this.commandRegistrar.register("topkills", Collections.emptyList(),
            new TopKillsCommandHandler(this, this.messages));
        this.commandRegistrar.register("topkillstreak", Collections.singletonList("topkillstreaks"),
            new TopKillstreakCommandHandler(this, this.messages, this.settings));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public PlayerCacheHolder getPlayerCacheHolder() {
        return this.service.getPlayerCacheHolder();
    }

    @Override
    public FactionCacheHolder getFactionCacheHolder() {
        return this.service.getFactionCacheHolder();
    }

    @Override
    public void sendLeaderboardMessage(CommandSender sender, LeaderboardType type) {
        this.service.sendLeaderboardMessage(sender, type);
    }

    @Override
    public void sendPlayerLeaderboard(CommandSender sender, PlayerBoardType type) {
        this.service.sendPlayerLeaderboard(sender, type);
    }

    @Override
    public void updateCacheValue(LeaderboardType type, UUID key, String name, int newValue) {
        this.service.updateCacheValue(type, key, name, newValue);
    }

    @Override
    public void removeFactionOnDisband(UUID factionId) {
        this.service.removeFactionOnDisband(factionId);
    }

    @Override
    public void deleteAllLeaderboards() {
        this.service.deleteAllLeaderboards();
    }
}
