package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.entity.Player;

public interface SotwScoreboard {

    void updateAll();

    void update(Player player);
}
