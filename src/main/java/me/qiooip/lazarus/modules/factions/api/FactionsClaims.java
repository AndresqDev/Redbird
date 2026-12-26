package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.Faction;
import org.bukkit.entity.Player;

public interface FactionsClaims {

    void removeAllClaims(Faction faction);

    void removeFromMapUsers(Player player);

    void saveClaims(boolean log);
}
