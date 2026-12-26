package me.qiooip.lazarus.integration;

import me.absurd.ncore.NCore;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_NCore implements ChatRanks {

    @Override
    public String rankName(Player player) {
        String rankName = NCore.api.useApi.getRank(player.getUniqueId());
        return rankName != null ? rankName : "";
    }

    @Override
    public String tag(Player player) {
        String tag = NCore.api.useApi.getTag(player.getUniqueId());
        return tag != null ? tag : "";
    }

    @Override
    public String prefix(Player player) {
        String prefix = NCore.api.useApi.getPrefix(player.getUniqueId());
        return prefix != null ? prefix : "";
    }

    @Override
    public String nameColor(Player player) {
        String nameColor = NCore.api.useApi.getNameColor(player.getUniqueId());
        return nameColor != null ? nameColor : "";
    }

    @Override
    public String suffix(Player player) {
        String suffix = NCore.api.useApi.getSuffix(player.getUniqueId());
        return suffix != null ? suffix : "";
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
