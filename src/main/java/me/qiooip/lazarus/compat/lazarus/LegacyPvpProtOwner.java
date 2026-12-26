package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtOwner;
import org.bukkit.entity.Player;

final class LegacyPvpProtOwner implements PvpProtOwner {

    private final Faction faction;

    LegacyPvpProtOwner(Faction faction) {
        this.faction = faction;
    }

    @Override
    public boolean isSafezone() {
        return this.faction.isSafezone();
    }

    @Override
    public boolean cancelsEntrance(Player player) {
        return this.faction.shouldCancelPvpTimerEntrance(player);
    }
}
