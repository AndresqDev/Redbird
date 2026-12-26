package me.qiooip.lazarus.modules.chat.api;

import org.bukkit.entity.Player;

public interface ChatApi {

    String prefix(Player player);

    void performLffCommand(Player player);
}
