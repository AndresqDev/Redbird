package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.scoreboard.ScoreboardLookup;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class FakeScoreboardLookup implements ScoreboardLookup {

    public final Map<Player, PlayerScoreboard> scoreboards = new HashMap<>();
    public final Set<Player> staffDisabled = new HashSet<>();

    @Override
    public PlayerScoreboard getPlayerScoreboard(Player player) {
        return this.scoreboards.get(player);
    }

    @Override
    public boolean isStaffSb(Player player) {
        return !this.staffDisabled.contains(player);
    }
}
