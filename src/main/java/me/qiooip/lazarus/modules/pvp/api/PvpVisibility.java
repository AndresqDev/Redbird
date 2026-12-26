package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Player;

public interface PvpVisibility {

    boolean isArmorHidden(Player player);

    void reapplyHiddenArmor(Player viewer);
}
