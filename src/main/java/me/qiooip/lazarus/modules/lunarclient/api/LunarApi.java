package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.entity.Player;

public interface LunarApi extends LunarPresence, LunarClientEvents {

    boolean isOnLunarClient(Player player);
}
