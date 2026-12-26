package me.qiooip.lazarus.integration;

import me.activated.core.api.player.PlayerData;
import me.activated.core.plugin.AquaCoreAPI;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_AquaCore implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return AquaCoreAPI.INSTANCE.getPlayerRank(player.getUniqueId()).getName();
    }

    @Override
    public String tag(Player player) {
        return AquaCoreAPI.INSTANCE.getTagFormat(player);
    }

    @Override
    public String prefix(Player player) {
        return AquaCoreAPI.INSTANCE.getPlayerRank(player.getUniqueId()).getPrefix();
    }

    @Override
    public String nameColor(Player player) {
        return AquaCoreAPI.INSTANCE.getPlayerNameColor(player.getUniqueId()).toString();
    }

    @Override
    public String suffix(Player player) {
        return AquaCoreAPI.INSTANCE.getPlayerRank(player.getUniqueId()).getSuffix();
    }

    @Override
    public String chatColor(Player player) {
        PlayerData data = AquaCoreAPI.INSTANCE.getPlayerData(player.getUniqueId());

        return data.getChatColor() != null ? data.getChatColor()
            .toString() : data.getHighestRank().getChatColor().toString();
    }
}
