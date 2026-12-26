package me.qiooip.lazarus.modules.display.api;

import org.bukkit.entity.Player;

public interface DisplayClient {

    int clientVersion(Player player);

    void sendHeaderAndFooter(Player player);
}
