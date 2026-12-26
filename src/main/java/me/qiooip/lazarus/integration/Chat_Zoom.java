package me.qiooip.lazarus.integration;

import club.frozed.core.ZoomAPI;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class Chat_Zoom implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return ZoomAPI.getRankName(player);
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return ZoomAPI.getRankPrefix(player);
    }

    @Override
    public String nameColor(Player player) {
        ChatColor nameColor = ZoomAPI.getNameColor(player);
        return nameColor != null ? nameColor.toString() : "";
    }

    @Override
    public String suffix(Player player) {
        return ZoomAPI.getRankSuffix(player);
    }

    @Override
    public String chatColor(Player player) {
        ChatColor chatColor = ZoomAPI.getChatColor(player);
        return chatColor != null ? chatColor.toString() : "";
    }
}
