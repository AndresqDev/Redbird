package me.qiooip.lazarus.modules.reclaim.support;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimChatPrefix;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeReclaimChatPrefix implements ReclaimChatPrefix {

    public String prefix = "RP";
    public final List<Player> requested = new ArrayList<>();

    @Override
    public String rankPrefix(Player player) {
        this.requested.add(player);
        return this.prefix;
    }
}
