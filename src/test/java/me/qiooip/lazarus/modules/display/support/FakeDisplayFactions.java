package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class FakeDisplayFactions implements DisplayFactions {

    public final Map<Player, PlayerFaction> factions = new HashMap<>();

    @Override
    public PlayerFaction getPlayerFaction(Player player) {
        return this.factions.get(player);
    }
}
