package me.qiooip.lazarus.modules.display.api;

import org.bukkit.entity.Player;

public interface DisplayStaff {

    boolean isInStaffMode(Player player);

    boolean isVanished(Player player);

    boolean isStaffChatEnabled(Player player);

    int vanishedAmount();
}
