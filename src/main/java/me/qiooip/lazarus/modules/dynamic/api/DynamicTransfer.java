package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.entity.Player;

public interface DynamicTransfer {

    void sendToHub(Player player, String serverName);
}
