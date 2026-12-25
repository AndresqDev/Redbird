package me.qiooip.lazarus.modules.minecartelevator.support;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorTimers;
import org.bukkit.entity.Player;

public final class FakeMinecartElevatorTimers implements MinecartElevatorTimers {

    public boolean combatTagged;

    @Override
    public boolean isCombatTagged(Player player) {
        return this.combatTagged;
    }
}
