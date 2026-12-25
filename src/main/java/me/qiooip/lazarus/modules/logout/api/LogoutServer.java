package me.qiooip.lazarus.modules.logout.api;

import org.bukkit.entity.Player;

import java.util.List;

public interface LogoutServer {

    List<Player> getOnlinePlayers();
}
