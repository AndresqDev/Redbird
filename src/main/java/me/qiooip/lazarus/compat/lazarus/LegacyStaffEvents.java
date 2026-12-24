package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staff.api.StaffEvents;
import me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent;
import org.bukkit.entity.Player;

public final class LegacyStaffEvents implements StaffEvents {

    @Override
    public void toggleStaffMode(Player player, boolean enable) {
        new StaffModeToggleEvent(player, enable);
    }
}
