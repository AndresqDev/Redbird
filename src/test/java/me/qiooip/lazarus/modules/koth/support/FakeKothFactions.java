package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothFactionRef;
import me.qiooip.lazarus.modules.koth.api.KothFactions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FakeKothFactions implements KothFactions {

    public final List<String> createdNames = new ArrayList<>();
    public final List<CommandSender> createSenders = new ArrayList<>();
    public final List<UUID> disbandedIds = new ArrayList<>();
    public final List<CommandSender> disbandSenders = new ArrayList<>();
    public final List<List<KothData>> removedLists = new ArrayList<>();
    public final List<Player> rewardedPlayers = new ArrayList<>();
    public final List<Integer> rewardedPoints = new ArrayList<>();
    public KothFactionRef created = new KothFactionRef(
        UUID.fromString("00000000-0000-0000-0000-000000000101"), "&6");
    public RuntimeException createFailure;

    @Override
    public KothFactionRef createKothFaction(String name, CommandSender sender) {
        this.createdNames.add(name);
        this.createSenders.add(sender);
        if(this.createFailure != null) {
            throw this.createFailure;
        }
        return this.created;
    }

    @Override
    public void disbandFaction(UUID factionId, CommandSender sender) {
        this.disbandedIds.add(factionId);
        this.disbandSenders.add(sender);
    }

    @Override
    public void removeFactionsWithoutKoths(List<KothData> koths) {
        this.removedLists.add(koths);
    }

    @Override
    public void rewardCapper(Player capper, int factionPoints) {
        this.rewardedPlayers.add(capper);
        this.rewardedPoints.add(factionPoints);
    }
}
