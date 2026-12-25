package me.qiooip.lazarus.modules.rankrevive.bukkit;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveApi;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveBroadcasts;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveDeathbans;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessages;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveRanks;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveTimers;
import me.qiooip.lazarus.modules.rankrevive.domain.RankReviveRank;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class RankReviveService implements RankReviveApi {

    private final RankReviveRanks ranks;
    private final RankReviveMessages messages;
    private final RankReviveTimers timers;
    private final RankReviveDeathbans deathbans;
    private final RankReviveBroadcasts broadcasts;
    private final List<RankReviveRank> rankRevives;

    public RankReviveService(
        RankReviveRanks ranks,
        RankReviveMessages messages,
        RankReviveTimers timers,
        RankReviveDeathbans deathbans,
        RankReviveBroadcasts broadcasts
    ) {
        this.ranks = Objects.requireNonNull(ranks, "ranks");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.deathbans = Objects.requireNonNull(deathbans, "deathbans");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.rankRevives = new ArrayList<>();
    }

    public void start() {
        this.rankRevives.clear();
        this.rankRevives.addAll(this.ranks.loadRanks());
    }

    public void stop() {
        this.rankRevives.clear();
    }

    private boolean hasRankRevivePermission(Player player) {
        for(RankReviveRank rankRevive : this.rankRevives) {
            if(player.hasPermission(rankRevive.permission())) {
                return true;
            }
        }
        return false;
    }

    private RankReviveRank getRankReviveData(Player player) {
        for(RankReviveRank rankRevive : this.rankRevives) {
            if(player.hasPermission(rankRevive.permission())) {
                return rankRevive;
            }
        }
        return null;
    }

    @Override
    public void performCommand(Player player, OfflinePlayer target) {
        if(!this.hasRankRevivePermission(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                RankReviveMessage.RANK_REVIVE_NO_PERMISSION));
            return;
        }

        if(this.timers.isActive(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                RankReviveMessage.RANK_REVIVE_COOLDOWN_ACTIVE)
                .replace("<seconds>", this.timers.dynamicTimeLeft(player)));
            return;
        }

        if(!this.deathbans.isDeathBanned(target.getUniqueId())) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                RankReviveMessage.RANK_REVIVE_NOT_DEATHBANNED)
                .replace("<player>", target.getName()));
            return;
        }

        RankReviveRank rankReviveData = this.getRankReviveData(player);

        this.deathbans.revive(target.getUniqueId());
        this.timers.activate(player, rankReviveData.cooldown() * 60);

        this.broadcasts.sendMessage(this.messages.message(
            RankReviveMessage.RANK_REVIVE_BROADCAST_MESSAGE)
            .replace("<rankName>", rankReviveData.name())
            .replace("<player>", player.getName())
            .replace("<target>", target.getName()));
    }
}
