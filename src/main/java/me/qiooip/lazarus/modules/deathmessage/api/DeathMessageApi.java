package me.qiooip.lazarus.modules.deathmessage.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public interface DeathMessageApi {

    String getPlayerName(OfflinePlayer player);

    String getKillerName(Player killer);
}
