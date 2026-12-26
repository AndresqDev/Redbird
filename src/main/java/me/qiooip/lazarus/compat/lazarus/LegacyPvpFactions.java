package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpFactions;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class LegacyPvpFactions implements PvpFactions {

    @Override
    public PvpFaction playerFaction(Player player) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(player);
        return faction == null ? null : new LegacyPvpFaction(faction);
    }

    @Override
    public PvpFaction playerFaction(UUID uuid) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(uuid);
        return faction == null ? null : new LegacyPvpFaction(faction);
    }
}
