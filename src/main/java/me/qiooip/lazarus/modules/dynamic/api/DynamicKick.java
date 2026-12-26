package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.entity.Player;

public interface DynamicKick {

    Player player();

    String kickMessage();

    void setCancelled(boolean cancelled);
}
