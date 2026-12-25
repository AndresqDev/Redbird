package me.qiooip.lazarus.modules.rankrevive.support;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveTimers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeRankReviveTimers implements RankReviveTimers {

    public boolean active;
    public String dynamicTimeLeft = "12:34";
    public final List<Player> activeChecks = new ArrayList<>();
    public final List<Player> activatedPlayers = new ArrayList<>();
    public final List<Integer> activatedSeconds = new ArrayList<>();

    @Override
    public boolean isActive(Player player) {
        this.activeChecks.add(player);
        return this.active;
    }

    @Override
    public String dynamicTimeLeft(Player player) {
        return this.dynamicTimeLeft;
    }

    @Override
    public void activate(Player player, int seconds) {
        this.activatedPlayers.add(player);
        this.activatedSeconds.add(seconds);
    }
}
