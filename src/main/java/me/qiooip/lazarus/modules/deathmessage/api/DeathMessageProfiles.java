package me.qiooip.lazarus.modules.deathmessage.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;

public interface DeathMessageProfiles {

    int playerKills(OfflinePlayer player);

    Integer killerKills(Player killer);

    boolean deathMessagesEnabled(Player player);

    List<Player> onlinePlayers();
}
