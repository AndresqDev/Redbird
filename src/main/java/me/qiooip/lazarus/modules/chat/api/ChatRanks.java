package me.qiooip.lazarus.modules.chat.api;

import org.bukkit.entity.Player;

public interface ChatRanks {

    String rankName(Player player);

    String tag(Player player);

    String prefix(Player player);

    String nameColor(Player player);

    String suffix(Player player);

    String chatColor(Player player);
}
