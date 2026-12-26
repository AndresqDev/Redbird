package me.qiooip.lazarus.modules.chat.bukkit;

import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public final class EmptyChatRanks implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return "";
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return "";
    }

    @Override
    public String nameColor(Player player) {
        return "";
    }

    @Override
    public String suffix(Player player) {
        return "";
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
