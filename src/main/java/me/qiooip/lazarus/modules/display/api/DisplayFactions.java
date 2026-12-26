package me.qiooip.lazarus.modules.display.api;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import org.bukkit.entity.Player;

public interface DisplayFactions {

    PlayerFaction getPlayerFaction(Player player);
}
