package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.timers.api.TimersFaction;

import java.util.UUID;

public final class LegacyTimersFaction implements TimersFaction {

    private final PlayerFaction faction;

    public LegacyTimersFaction(PlayerFaction faction) {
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
    public double dtr() {
        return this.faction.getDtr();
    }

    @Override
    public double maxDtr() {
        return this.faction.getMaxDtr();
    }

    @Override
    public boolean frozen() {
        return this.faction.isFrozen();
    }

    @Override
    public void setDtr(double dtr) {
        this.faction.setDtr(dtr);
    }

    @Override
    public void clearRallyLocation() {
        this.faction.setRallyLocation(null);
    }

    @Override
    public void sendMessage(String message) {
        this.faction.sendMessage(message);
    }

    @Override
    public boolean equals(Object object) {
        if(!(object instanceof LegacyTimersFaction)) return false;
        return this.id().equals(((LegacyTimersFaction) object).id());
    }

    @Override
    public int hashCode() {
        return this.id().hashCode();
    }
}
