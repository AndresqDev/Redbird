package me.qiooip.lazarus.modules.kitmap.api;

import org.bukkit.entity.Player;

public interface KitmapTimers {

    void clearPvpProtections();

    void cancelTeleport(Player player);
}
