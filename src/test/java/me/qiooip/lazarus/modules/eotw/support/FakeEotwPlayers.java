package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwPlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeEotwPlayers implements EotwPlayers {

    public final List<Player> players = new ArrayList<>();
    public int calls;

    @Override
    public List<Player> onlinePlayers() {
        this.calls++;
        return new ArrayList<>(this.players);
    }
}
