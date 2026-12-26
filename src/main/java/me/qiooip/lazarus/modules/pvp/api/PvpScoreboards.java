package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Player;

public interface PvpScoreboards {

    void updateTabRelations(Player player, boolean lunarOnly);
}
