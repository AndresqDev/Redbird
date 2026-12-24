package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.staff.api.StaffModeQuery;
import org.bukkit.entity.Player;

public final class LegacyStaffModeQuery implements StaffModeQuery {

    @Override
    public boolean isInStaffMode(Player player) {
        return Lazarus.getInstance().getStaffModeManager().isInStaffMode(player);
    }
}
