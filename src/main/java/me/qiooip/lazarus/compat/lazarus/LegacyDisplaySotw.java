package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.display.api.ScoreboardSotw;
import org.bukkit.entity.Player;

public final class LegacyDisplaySotw implements ScoreboardSotw {

    @Override
    public boolean isUnderSotwProtection(Player player) {
        return Lazarus.getInstance().getSotwHandler().isUnderSotwProtection(player);
    }
}
