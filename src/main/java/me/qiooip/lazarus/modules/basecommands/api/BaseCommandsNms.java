package me.qiooip.lazarus.modules.basecommands.api;

import org.bukkit.entity.Player;

public interface BaseCommandsNms {

    boolean isSpigot18();

    void toggleInvulnerable(Player player);

    boolean isInvulnerable(Player player);

    int getPing(Player player);
}
