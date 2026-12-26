package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsTimers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class FakeFactionsTimers implements FactionsTimers {

    public boolean createCooldownActive;
    public long createCooldownRemaining;
    public int activateCreateCooldownCalls;
    public final List<DtrCall> addedDtr = new ArrayList<>();
    public final List<PlayerFaction> removedDtr = new ArrayList<>();
    public final List<UUID> cancelledFreeze = new ArrayList<>();
    public final List<PlayerFaction> activatedRally = new ArrayList<>();
    public final List<UUID> cancelledRally = new ArrayList<>();
    public final Set<UUID> activeHomeTeleports = new HashSet<>();
    public final List<UUID> cancelledHomeTeleports = new ArrayList<>();
    public final List<Long> formattedDurations = new ArrayList<>();

    @Override
    public boolean isCreateCooldownActive(Player player) {
        return this.createCooldownActive;
    }

    @Override
    public long createCooldownRemaining(Player player) {
        return this.createCooldownRemaining;
    }

    @Override
    public void activateCreateCooldown(Player player) {
        this.activateCreateCooldownCalls++;
    }

    @Override
    public String formatDurationWords(long millis) {
        this.formattedDurations.add(millis);
        return "D" + millis;
    }

    @Override
    public void addDtrRegen(PlayerFaction faction, double dtr) {
        this.addedDtr.add(new DtrCall(faction, dtr));
    }

    @Override
    public void removeDtrRegen(PlayerFaction faction) {
        this.removedDtr.add(faction);
    }

    @Override
    public void cancelFactionFreeze(UUID factionId) {
        this.cancelledFreeze.add(factionId);
    }

    @Override
    public void activateRally(PlayerFaction faction) {
        this.activatedRally.add(faction);
    }

    @Override
    public void cancelRally(UUID factionId) {
        this.cancelledRally.add(factionId);
    }

    @Override
    public boolean isHomeTeleportActive(UUID uuid) {
        return this.activeHomeTeleports.contains(uuid);
    }

    @Override
    public void cancelHomeTeleport(UUID uuid) {
        this.activeHomeTeleports.remove(uuid);
        this.cancelledHomeTeleports.add(uuid);
    }

    public static final class DtrCall {

        public final PlayerFaction faction;
        public final double dtr;

        private DtrCall(PlayerFaction faction, double dtr) {
            this.faction = faction;
            this.dtr = dtr;
        }
    }
}
