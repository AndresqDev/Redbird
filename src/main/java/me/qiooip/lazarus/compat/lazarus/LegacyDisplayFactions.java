package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import org.bukkit.entity.Player;

public final class LegacyDisplayFactions implements DisplayFactions {

    @Override
    public PlayerFaction getPlayerFaction(Player player) {
        return FactionsManager.getInstance().getPlayerFaction(player);
    }
}
