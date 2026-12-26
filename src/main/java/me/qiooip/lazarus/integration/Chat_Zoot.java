package me.qiooip.lazarus.integration;

import com.minexd.zoot.ZootAPI;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_Zoot implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return ZootAPI.getRankOfPlayer(player).getDisplayName();
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return ZootAPI.getRankOfPlayer(player).getPrefix();
    }

    @Override
    public String nameColor(Player player) {
        return ZootAPI.getColorOfPlayer(player).toString();
    }

    @Override
    public String suffix(Player player) {
        return ZootAPI.getRankOfPlayer(player).getSuffix();
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
