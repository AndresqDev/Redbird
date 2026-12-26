package me.qiooip.lazarus.integration;

import com.broustudio.AtomAPI.AtomAPI;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_Atom implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return AtomAPI.getInstance().rankManager.getRank(player.getUniqueId());
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return AtomAPI.getInstance().rankManager.getRankPrefix(player.getUniqueId());
    }

    @Override
    public String nameColor(Player player) {
        return AtomAPI.getInstance().rankManager.getRankColor(player.getUniqueId());
    }

    @Override
    public String suffix(Player player) {
        return AtomAPI.getInstance().rankManager.getRankSuffix(player.getUniqueId());
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
