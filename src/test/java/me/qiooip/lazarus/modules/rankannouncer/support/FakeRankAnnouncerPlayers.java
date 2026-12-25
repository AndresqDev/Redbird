package me.qiooip.lazarus.modules.rankannouncer.support;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerPlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeRankAnnouncerPlayers implements RankAnnouncerPlayers {

    public final List<Player> players = new ArrayList<>();
    public int calls;

    @Override
    public List<Player> onlinePlayers() {
        this.calls++;
        return this.players;
    }
}
