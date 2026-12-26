package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpSotw;
import org.bukkit.entity.Player;

public final class LegacyPvpSotw implements PvpSotw {

    @Override
    public boolean isUnderSotwProtection(Player player) {
        return Lazarus.getInstance().getSotwHandler().isUnderSotwProtection(player);
    }
}
