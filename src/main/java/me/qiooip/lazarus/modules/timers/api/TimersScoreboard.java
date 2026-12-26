package me.qiooip.lazarus.modules.timers.api;

import org.bukkit.entity.Player;

public interface TimersScoreboard {

    void updateTabRelations(Player player, boolean lunarOnly);

    void updateTabRelationsOnline(boolean lunarOnly);
}
