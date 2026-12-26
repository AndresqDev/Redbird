package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class FakeDisplayClaims implements DisplayClaims {

    public final Map<Player, Faction> factions = new HashMap<>();

    @Override
    public Faction getFactionAt(Player player) {
        return this.factions.get(player);
    }
}
