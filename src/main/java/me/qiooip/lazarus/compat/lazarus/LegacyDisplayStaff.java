package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import org.bukkit.entity.Player;

public final class LegacyDisplayStaff implements DisplayStaff {

    @Override
    public boolean isInStaffMode(Player player) {
        return Lazarus.getInstance().getStaffModeManager().isInStaffMode(player);
    }

    @Override
    public boolean isVanished(Player player) {
        return Lazarus.getInstance().getVanishManager().isVanished(player);
    }

    @Override
    public boolean isStaffChatEnabled(Player player) {
        return Lazarus.getInstance().getStaffChatHandler().isStaffChatEnabled(player);
    }

    @Override
    public int vanishedAmount() {
        return Lazarus.getInstance().getVanishManager().vanishedAmount();
    }
}
