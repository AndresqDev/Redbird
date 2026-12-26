package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.modules.factions.api.FactionsClaims;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeFactionsClaims implements FactionsClaims {

    public final List<Faction> removedClaims = new ArrayList<>();
    public final List<Player> removedMapUsers = new ArrayList<>();
    public final List<Boolean> saveClaimsCalls = new ArrayList<>();

    @Override
    public void removeAllClaims(Faction faction) {
        this.removedClaims.add(faction);
    }

    @Override
    public void removeFromMapUsers(Player player) {
        this.removedMapUsers.add(player);
    }

    @Override
    public void saveClaims(boolean log) {
        this.saveClaimsCalls.add(log);
    }
}
