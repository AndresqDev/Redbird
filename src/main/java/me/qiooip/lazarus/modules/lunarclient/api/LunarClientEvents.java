package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.entity.Player;

public interface LunarClientEvents {

    void onPlayerRegister(Player player);

    void onPlayerUnregister(Player player);

    void onStaffModeToggle(Player player, boolean enable);
}
