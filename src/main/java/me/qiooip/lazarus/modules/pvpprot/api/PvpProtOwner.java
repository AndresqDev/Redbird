package me.qiooip.lazarus.modules.pvpprot.api;

import org.bukkit.entity.Player;

public interface PvpProtOwner {

    boolean isSafezone();

    boolean cancelsEntrance(Player player);
}
