package me.qiooip.lazarus.integration;

import com.mizuledevelopment.chronium.api.ChroniumAPI;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_Chronium implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return ChroniumAPI.getApiInstance().getRankName(player.getUniqueId());
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return ChroniumAPI.getApiInstance().getPrefix(player.getUniqueId());
    }

    @Override
    public String nameColor(Player player) {
        return ChroniumAPI.getApiInstance().getRankColor(player.getUniqueId());
    }

    @Override
    public String suffix(Player player) {
        return ChroniumAPI.getApiInstance().getSuffix(player.getUniqueId());
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
