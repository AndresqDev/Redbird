package me.qiooip.lazarus.modules.display.api;

import me.qiooip.lazarus.factions.Faction;
import org.bukkit.entity.Player;

public interface DisplayClaims {

    Faction getFactionAt(Player player);
}
