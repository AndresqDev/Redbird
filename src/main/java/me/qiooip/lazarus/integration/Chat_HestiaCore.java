package me.qiooip.lazarus.integration;

import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import me.quartz.hestia.HestiaAPI;
import org.bukkit.entity.Player;

public class Chat_HestiaCore implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return HestiaAPI.instance.getRank(player.getUniqueId());
    }

    @Override
    public String tag(Player player) {
        return HestiaAPI.instance.getTag(player.getUniqueId());
    }

    @Override
    public String prefix(Player player) {
        return HestiaAPI.instance.getRankPrefix(player.getUniqueId());
    }

    @Override
    public String nameColor(Player player) {
        return HestiaAPI.instance.getRankColor(player.getUniqueId()).toString();
    }

    @Override
    public String suffix(Player player) {
        return HestiaAPI.instance.getRankSuffix(player.getUniqueId());
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
