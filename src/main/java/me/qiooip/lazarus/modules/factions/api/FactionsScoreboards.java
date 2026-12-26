package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.entity.Player;

import java.util.List;

public interface FactionsScoreboards {

    void updateTabRelations(List<Player> updateFor, List<Player> toUpdate, boolean lunarOnly);
}
