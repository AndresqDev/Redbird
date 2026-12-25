package me.qiooip.lazarus.modules.koth.api;

import me.qiooip.lazarus.games.koth.KothData;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public interface KothFactions {

    KothFactionRef createKothFaction(String name, CommandSender sender);

    void disbandFaction(UUID factionId, CommandSender sender);

    void removeFactionsWithoutKoths(List<KothData> koths);

    void rewardCapper(Player capper, int factionPoints);
}
