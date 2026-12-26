package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffScoreboards;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import org.bukkit.entity.Player;

public final class LegacyStaffCommandsScoreboards implements StaffScoreboards {

    @Override
    public void toggleStaffScoreboard(Player player) {
        ScoreboardManager.getInstance().toggleStaffScoreboard(player);
    }
}
