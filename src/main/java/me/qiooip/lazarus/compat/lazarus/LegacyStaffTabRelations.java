package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staff.api.StaffTabRelations;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import org.bukkit.entity.Player;

public final class LegacyStaffTabRelations implements StaffTabRelations {

    @Override
    public void updateTabRelations(Player player) {
        ScoreboardManager.getInstance().updateTabRelations(player, false);
    }
}
