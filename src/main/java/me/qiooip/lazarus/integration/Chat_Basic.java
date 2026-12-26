package me.qiooip.lazarus.integration;

import com.broustudio.CoreAPI.CoreAPI;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_Basic implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return CoreAPI.plugin.rankManager.getRank(player.getUniqueId());
    }

    @Override
    public String tag(Player player) {
        String tag = CoreAPI.plugin.tagManager.getTagDisplay(player.getUniqueId());
        return tag != null ? tag : "";
    }

    @Override
    public String prefix(Player player) {
        String prefix = CoreAPI.plugin.rankManager.getRankPrefix(player.getUniqueId());
        return prefix != null ? prefix : "";
    }

    @Override
    public String nameColor(Player player) {
        String nameColor = CoreAPI.plugin.rankManager.getRankColor(player.getUniqueId());
        return nameColor != null ? nameColor : "";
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
