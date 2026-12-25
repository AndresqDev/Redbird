package me.qiooip.lazarus.modules.reboot.api;

import org.bukkit.entity.Player;

import java.util.List;

public interface RebootServer {

    List<Player> onlinePlayers();

    void kick(Player player, String reason);

    void setupRestartScript();

    void shutdown();
}
