package me.qiooip.lazarus.integration;

import land.potion.core.api.CoreAPI;
import land.potion.core.api.tag.Tag;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_Core implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return CoreAPI.getInstance().getRank(player).getName();
    }

    @Override
    public String tag(Player player) {
        Tag tag = CoreAPI.getInstance().getTag(player);
        return tag != null ? tag.getPrefix() : "";
    }

    @Override
    public String prefix(Player player) {
        return CoreAPI.getInstance().getRank(player).getPrefix();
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
