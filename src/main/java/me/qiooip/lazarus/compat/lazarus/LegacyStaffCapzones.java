package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.staff.api.StaffCapzones;
import org.bukkit.entity.Player;

public final class LegacyStaffCapzones implements StaffCapzones {

    @Override
    public void togglePlayerCapzone(Player player, boolean join) {
        Lazarus.getInstance().getKothManager().togglePlayerCapzone(player, join);
        Lazarus.getInstance().getConquestManager().togglePlayerCapzone(player, join);
    }
}
