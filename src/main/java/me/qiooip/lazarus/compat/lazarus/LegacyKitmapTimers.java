package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.kitmap.api.KitmapTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.entity.Player;

public final class LegacyKitmapTimers implements KitmapTimers {

    @Override
    public void clearPvpProtections() {
        TimerManager.getInstance().getPvpProtTimer().clearPvpProtections();
    }

    @Override
    public void cancelTeleport(Player player) {
        TimerManager.getInstance().getTeleportTimer().cancel(player);
    }
}
