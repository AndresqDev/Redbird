package me.qiooip.lazarus.modules.rankrevive.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;

public interface RankReviveServer {

    List<Player> getOnlinePlayers();

    OfflinePlayer findOfflinePlayer(String name);

    void runAsync(Runnable runnable);
}
