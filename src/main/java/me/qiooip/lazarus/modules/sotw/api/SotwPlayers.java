package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.entity.Player;

import java.util.Collection;

public interface SotwPlayers {

    Collection<? extends Player> onlinePlayers();

    boolean isVanished(Player player);

    void hide(Player viewer, Player target);

    void show(Player viewer, Player target);
}
