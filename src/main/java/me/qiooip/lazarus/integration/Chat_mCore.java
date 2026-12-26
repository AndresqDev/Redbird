package me.qiooip.lazarus.integration;

import me.abhi.core.CoreAPI;
import me.abhi.core.rank.Rank;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

public class Chat_mCore implements ChatRanks {

    private Rank getRank(Player player) {
        return CoreAPI.getRank(player);
    }

    @Override
    public String rankName(Player player) {
        Rank rank = this.getRank(player);
        return rank == null ? "" : rank.getName();
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        Rank rank = this.getRank(player);
        return rank == null ? "" : rank.getPrefix() == null ? "" : rank.getPrefix();
    }

    @Override
    public String nameColor(Player player) {
        Rank rank = this.getRank(player);
        return rank == null ? "" : rank.getLitePrefix() == null ? "" : rank.getLitePrefix();
    }

    @Override
    public String suffix(Player player) {
        Rank rank = this.getRank(player);
        return rank == null ? "" : rank.getSuffix() == null ? "" : rank.getSuffix();
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
