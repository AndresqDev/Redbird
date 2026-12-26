package me.qiooip.lazarus.modules.display.api;

import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.tab.PlayerTab;
import org.bukkit.entity.Player;

public interface DisplayNms extends DisplayClient {

    PlayerScoreboard newPlayerScoreboard(Player player);

    PlayerTab newPlayerTab(Player player);
}
