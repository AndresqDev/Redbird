package me.qiooip.lazarus.modules.topcommands.api;

import org.bukkit.entity.Player;

public interface TopCommandsVanish {

    Vanish vanish();

    interface Vanish {

        boolean isVanished(Player player);

        int vanishedAmount();
    }
}
