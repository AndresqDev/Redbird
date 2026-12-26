package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFaction;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFactions;
import org.bukkit.entity.Player;

public final class LegacyLunarFactions implements LunarFactions {

    @Override
    public LunarFaction getPlayerFaction(Player player) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(player);
        return faction == null ? null : new LegacyLunarFaction(faction);
    }
}
