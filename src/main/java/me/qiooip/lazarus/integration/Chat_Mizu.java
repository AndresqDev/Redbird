package me.qiooip.lazarus.integration;

import com.broustudio.MizuAPI.MizuAPI;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_Mizu implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return MizuAPI.getAPI().getRank(player.getUniqueId());
    }

    @Override
    public String tag(Player player) {
        String tag = MizuAPI.getAPI().getTag(player.getUniqueId());
        String displayTag = MizuAPI.getAPI().getTagDisplay(tag);

        return displayTag != null ? displayTag : "";
    }

    @Override
    public String prefix(Player player) {
        String rankPrefix = MizuAPI.getAPI().getRankPrefix(this.rankName(player));
        return rankPrefix != null ? rankPrefix : "";
    }

    @Override
    public String nameColor(Player player) {
        String nameColor = MizuAPI.getAPI().getRankColor(this.rankName(player));
        return nameColor != null ? nameColor : "";
    }

    @Override
    public String suffix(Player player) {
        String rankSuffix = MizuAPI.getAPI().getRankSuffix(this.rankName(player));
        return rankSuffix != null ? rankSuffix : "";
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
