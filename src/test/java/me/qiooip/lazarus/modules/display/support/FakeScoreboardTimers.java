package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.ScoreboardTimers;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FakeScoreboardTimers implements ScoreboardTimers {

    public final Set<Player> archerTag = new HashSet<>();
    public final Map<Player, List<String[]>> entries = new HashMap<>();
    public final List<PlayerScoreboard> customTimerCalls = new ArrayList<>();
    public final List<String> events = new ArrayList<>();

    public void addEntry(Player player, String placeholder, String entry) {
        this.entries.computeIfAbsent(player, key -> new ArrayList<>()).add(new String[] { placeholder, entry });
    }

    @Override
    public void visitActiveScoreboardTimers(Player player, ScoreboardTimerVisitor visitor) {
        this.events.add("timers:" + player.getName());
        List<String[]> playerEntries = this.entries.get(player);

        if(playerEntries == null) return;

        for(String[] entry : playerEntries) {
            visitor.add(entry[0], entry[1]);
        }
    }

    @Override
    public boolean isArcherTagActive(Player player) {
        return this.archerTag.contains(player);
    }

    @Override
    public void handleCustomTimer(PlayerScoreboard scoreboard) {
        this.customTimerCalls.add(scoreboard);
        this.events.add("customTimer");
    }
}
