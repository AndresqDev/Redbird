package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.ScoreboardPvpClass;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeScoreboardPvpClass implements ScoreboardPvpClass {

    public final List<Player> players = new ArrayList<>();
    public final List<PlayerScoreboard> scoreboards = new ArrayList<>();

    @Override
    public void applyActivePvpClass(Player player, PlayerScoreboard scoreboard) {
        this.players.add(player);
        this.scoreboards.add(scoreboard);
    }
}
