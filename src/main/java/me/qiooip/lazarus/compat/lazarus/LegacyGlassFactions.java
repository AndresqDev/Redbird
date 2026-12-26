package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.api.GlassFactions;
import org.bukkit.entity.Player;

public final class LegacyGlassFactions implements GlassFactions {

    @Override
    public PlayerFaction getPlayerFaction(Player player) {
        return FactionsManager.getInstance().getPlayerFaction(player);
    }
}
