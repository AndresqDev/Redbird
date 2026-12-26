package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.PvpScoreboard;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.ChatColor;

public final class LegacyPvpScoreboard implements PvpScoreboard {

    private final PlayerScoreboard scoreboard;

    public LegacyPvpScoreboard(PlayerScoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    @Override
    public void addLine(ChatColor color) {
        this.scoreboard.addLine(color);
    }

    @Override
    public void add(String placeholder, String value) {
        this.scoreboard.add(placeholder, value);
    }
}
