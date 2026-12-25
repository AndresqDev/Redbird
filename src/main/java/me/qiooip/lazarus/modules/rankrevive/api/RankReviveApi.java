package me.qiooip.lazarus.modules.rankrevive.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public interface RankReviveApi {

    void performCommand(Player player, OfflinePlayer target);
}
