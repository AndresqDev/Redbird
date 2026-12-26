package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.DisplayNms;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.tab.PlayerTab;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDisplayNms implements DisplayNms {

    public PlayerScoreboard scoreboard;
    public PlayerTab tab;
    public int clientVersion = 47;
    public final List<Player> scoreboardRequests = new ArrayList<>();
    public final List<Player> tabRequests = new ArrayList<>();
    public final List<Integer> clientVersionRequests = new ArrayList<>();
    public final List<Player> headerFooterRequests = new ArrayList<>();

    @Override
    public PlayerScoreboard newPlayerScoreboard(Player player) {
        this.scoreboardRequests.add(player);
        return this.scoreboard;
    }

    @Override
    public PlayerTab newPlayerTab(Player player) {
        this.tabRequests.add(player);
        return this.tab;
    }

    @Override
    public int clientVersion(Player player) {
        this.clientVersionRequests.add(1);
        return this.clientVersion;
    }

    @Override
    public void sendHeaderAndFooter(Player player) {
        this.headerFooterRequests.add(player);
    }
}
