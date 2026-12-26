package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersGames;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeTimersGames implements TimersGames {

    public boolean eotwActive;
    public final Map<UUID, Boolean> sotwEnabled = new HashMap<>();
    public final List<Integer> startEotwDelays = new ArrayList<>();
    public final List<Integer> startPurgeDurations = new ArrayList<>();
    public int showSotwCalls;

    @Override
    public boolean eotwActive() {
        return this.eotwActive;
    }

    @Override
    public void startEotw(int delay) {
        this.startEotwDelays.add(delay);
    }

    @Override
    public boolean isPlayerSotwEnabled(Player player) {
        return Boolean.TRUE.equals(this.sotwEnabled.get(player.getUniqueId()));
    }

    @Override
    public void showSotwInvisiblePlayers() {
        this.showSotwCalls++;
    }

    @Override
    public void startPurge(int purgeDuration) {
        this.startPurgeDurations.add(purgeDuration);
    }
}
