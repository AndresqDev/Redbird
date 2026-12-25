package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyMinecartElevatorScheduler implements MinecartElevatorScheduler {

    @Override
    public void runSync(Runnable action) {
        Tasks.sync(action::run);
    }
}
