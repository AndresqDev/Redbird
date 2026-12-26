package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpStaff;
import org.bukkit.entity.Player;

public final class LegacyPvpStaff implements PvpStaff {

    @Override
    public boolean isInStaffModeOrVanished(Player player) {
        return Lazarus.getInstance().getStaffModeManager().isInStaffModeOrVanished(player);
    }
}
