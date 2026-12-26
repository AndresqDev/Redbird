package me.qiooip.lazarus.integration;

import com.voltanemc.spark.player.SparkPlayer;
import com.voltanemc.spark.player.prefix.Prefix;
import com.voltanemc.spark.player.rank.Rank;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_Spark implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return SparkPlayer.getByUUID(player.getUniqueId()).getActiveRank().getName();
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        Rank rank = SparkPlayer.getByUUID(player.getUniqueId()).getActiveRank();
        return rank.getPrefix() != null ? rank.getPrefix() : "";
    }

    @Override
    public String nameColor(Player player) {
        return "";
    }

    @Override
    public String suffix(Player player) {
        Prefix prefix = SparkPlayer.getByUUID(player.getUniqueId()).getActivePrefix();
        return prefix != null ? prefix.getDisplay() : "";
    }

    @Override
    public String chatColor(Player player) {
        return SparkPlayer.getByUUID(player.getUniqueId()).getChatColor();
    }
}
