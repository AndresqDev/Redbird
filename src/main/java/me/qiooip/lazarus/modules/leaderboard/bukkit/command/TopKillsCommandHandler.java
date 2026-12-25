package me.qiooip.lazarus.modules.leaderboard.bukkit.command;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import org.bukkit.command.CommandSender;

public final class TopKillsCommandHandler extends TopCommandHandler {

    public TopKillsCommandHandler(LeaderboardApi api, LeaderboardMessages messages) {
        super(api, messages, "lazarus.topkills");
    }

    @Override
    void executeAllowed(CommandSender sender, String[] args) {
        this.api.sendPlayerLeaderboard(sender, PlayerBoardType.KILLS);
    }
}
