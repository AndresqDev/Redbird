package me.qiooip.lazarus.modules.leaderboard.bukkit.command;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardSettings;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import org.bukkit.command.CommandSender;

public final class TopKillstreakCommandHandler extends TopCommandHandler {

    private final LeaderboardSettings settings;

    public TopKillstreakCommandHandler(LeaderboardApi api, LeaderboardMessages messages,
                                       LeaderboardSettings settings) {
        super(api, messages, "lazarus.topkillstreak");
        this.settings = settings;
    }

    @Override
    void executeAllowed(CommandSender sender, String[] args) {
        if(!this.settings.kitmapModeEnabled()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                LeaderboardMessage.LEADERBOARDS_KITMAP_MODE_ONLY));
            return;
        }

        this.api.sendPlayerLeaderboard(sender, PlayerBoardType.KILLSTREAK);
    }
}
