package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersFaction;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeTimersFactions implements TimersFactions {

    public final Map<UUID, FakeTimersFaction> factions = new LinkedHashMap<>();
    public final List<Player> stuckRemovals = new ArrayList<>();

    public FakeTimersFaction add(FakeTimersFaction faction) {
        this.factions.put(faction.id(), faction);
        return faction;
    }

    @Override
    public List<TimersFaction> playerFactions() {
        return new ArrayList<>(this.factions.values());
    }

    @Override
    public TimersFaction playerFaction(UUID uuid) {
        return this.factions.get(uuid);
    }

    @Override
    public void removeStuckInitialLocation(Player player) {
        this.stuckRemovals.add(player);
    }
}
