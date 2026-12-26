package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicChat;
import org.bukkit.entity.Player;

public final class FakeDynamicChat implements DynamicChat {

    public String prefix = "RANK";
    public int calls;

    @Override
    public String rankPrefix(Player player) {
        this.calls++;
        return this.prefix;
    }
}
