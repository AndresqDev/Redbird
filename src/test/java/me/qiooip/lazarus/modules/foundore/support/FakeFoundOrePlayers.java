package me.qiooip.lazarus.modules.foundore.support;

import me.qiooip.lazarus.modules.foundore.api.FoundOrePlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeFoundOrePlayers implements FoundOrePlayers {

    public final List<Player> onlinePlayers = new ArrayList<>();

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }
}
