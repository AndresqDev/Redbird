package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyRankAnnouncerPlayers implements RankAnnouncerPlayers {

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }
}
