package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import org.bukkit.entity.Player;

public interface ClaimsFactions {

    PlayerFaction getPlayerFaction(Player player);
}
