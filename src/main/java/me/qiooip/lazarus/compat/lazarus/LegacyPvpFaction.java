package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public final class LegacyPvpFaction implements PvpFaction {

    private final PlayerFaction faction;

    public LegacyPvpFaction(PlayerFaction faction) {
        this.faction = faction;
    }

    public PlayerFaction faction() {
        return this.faction;
    }

    @Override
    public UUID id() {
        return this.faction.getId();
    }

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return this.faction.getOnlinePlayers();
    }

    @Override
    public boolean isAlly(PvpFaction other) {
        if(!(other instanceof LegacyPvpFaction)) return false;
        return this.faction.isAlly(((LegacyPvpFaction) other).faction);
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof PvpFaction)) return false;
        PvpFaction faction = (PvpFaction) other;
        return this.id().equals(faction.id());
    }

    @Override
    public int hashCode() {
        return this.id().hashCode();
    }
}
