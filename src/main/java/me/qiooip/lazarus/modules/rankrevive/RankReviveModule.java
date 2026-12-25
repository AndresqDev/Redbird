package me.qiooip.lazarus.modules.rankrevive;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveApi;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveBroadcasts;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveDeathbans;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessages;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveRanks;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveServer;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveTimers;
import me.qiooip.lazarus.modules.rankrevive.bukkit.RankReviveService;
import me.qiooip.lazarus.modules.rankrevive.bukkit.command.RankReviveCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class RankReviveModule implements Module, RankReviveApi {

    private final RankReviveService service;
    private final RankReviveMessages messages;
    private final RankReviveServer server;
    private final CommandRegistrar commandRegistrar;

    public RankReviveModule(
        RankReviveRanks ranks,
        RankReviveMessages messages,
        RankReviveTimers timers,
        RankReviveDeathbans deathbans,
        RankReviveBroadcasts broadcasts,
        RankReviveServer server,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new RankReviveService(ranks, messages, timers, deathbans, broadcasts);
    }

    @Override
    public String name() {
        return "rankrevive";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("rankrevive", Collections.emptyList(),
            new RankReviveCommandHandler(this, this.messages, this.server));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void performCommand(Player player, OfflinePlayer target) {
        this.service.performCommand(player, target);
    }
}
