package me.qiooip.lazarus.modules.leaderboard.bukkit.command;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import org.bukkit.command.CommandSender;

public final class TopDeathsCommandHandler extends TopCommandHandler {

    public TopDeathsCommandHandler(LeaderboardApi api, LeaderboardMessages messages) {
        super(api, messages, "lazarus.topdeaths");
    }

    @Override
    void executeAllowed(CommandSender sender, String[] args) {
        this.api.sendPlayerLeaderboard(sender, PlayerBoardType.DEATHS);
    }
}
