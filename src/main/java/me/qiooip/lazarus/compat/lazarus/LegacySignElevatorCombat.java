package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.signelevator.api.SignElevatorCombat;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.entity.Player;

public final class LegacySignElevatorCombat implements SignElevatorCombat {

    @Override
    public boolean isTagged(Player player) {
        return TimerManager.getInstance().getCombatTagTimer().isActive(player);
    }
}
