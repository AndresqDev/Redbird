package me.qiooip.lazarus.modules.reclaim.bukkit;

import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimBroadcasts;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimChatPrefix;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimDispatcher;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessages;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimRanks;
import me.qiooip.lazarus.modules.reclaim.domain.ReclaimRank;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ReclaimService implements ReclaimApi {

    private final ProfilesApi profiles;
    private final ReclaimRanks ranksProvider;
    private final ReclaimMessages messages;
    private final ReclaimDispatcher dispatcher;
    private final ReclaimChatPrefix chatPrefix;
    private final ReclaimBroadcasts broadcasts;
    private final List<ReclaimRank> ranks;

    public ReclaimService(
        ProfilesApi profiles,
        ReclaimRanks ranksProvider,
        ReclaimMessages messages,
        ReclaimDispatcher dispatcher,
        ReclaimChatPrefix chatPrefix,
        ReclaimBroadcasts broadcasts
    ) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.ranksProvider = Objects.requireNonNull(ranksProvider, "ranksProvider");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
        this.chatPrefix = Objects.requireNonNull(chatPrefix, "chatPrefix");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.ranks = new ArrayList<>();
    }

    public void start() {
        this.ranks.clear();
        this.ranks.addAll(this.ranksProvider.loadRanks());
    }

    public void stop() {
        this.ranks.clear();
    }

    private boolean hasReclaimPermission(Player player) {
        return this.ranks.stream().anyMatch(rank -> player.hasPermission(rank.permission()));
    }

    private ReclaimRank getReclaim(Player player) {
        return this.ranks.stream().filter(rank -> player.hasPermission(rank.permission()))
            .findFirst().orElse(null);
    }

    @Override
    public void performCommand(Player player) {
        if(!this.hasReclaimPermission(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                ReclaimMessage.RECLAIM_NO_PERMISSION));
            return;
        }

        Userdata data = this.profiles.getUserdata(player);

        if(data.isReclaimUsed()) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                ReclaimMessage.RECLAIM_ALREADY_USED));
            return;
        }

        data.setReclaimUsed(true);

        ReclaimRank rank = this.getReclaim(player);

        for(String command : rank.commands()) {
            this.dispatcher.dispatchConsoleCommand(command.replace("<player>", player.getName()));
        }

        String rankPrefix = this.chatPrefix.rankPrefix(player);

        this.broadcasts.sendMessage(this.messages.message(ReclaimMessage.RECLAIM_BROADCAST_MESSAGE)
            .replace("<rankName>", rank.name())
            .replace("<rankPrefix>", rankPrefix)
            .replace("<player>", player.getName()));
    }
}
